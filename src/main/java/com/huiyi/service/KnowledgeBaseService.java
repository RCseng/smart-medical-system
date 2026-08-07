package com.huiyi.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.huiyi.entity.*;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 知识库服务：启动时从 MySQL 提取数据，构建 TF-IDF 向量索引存入 Redis
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KnowledgeBaseService {

    private final VectorSearchService vectorSearchService;
    private final AccountService accountService;
    private final DoctorService doctorService;
    private final DoctorLevelService doctorLevelService;
    private final com.huiyi.service.DrugService drugService;
    private final com.huiyi.service.DrugCompanyService drugCompanyService;
    private final com.huiyi.service.CompanyPolicyService companyPolicyService;
    private final com.huiyi.service.MedicalPolicyService medicalPolicyService;
    private final com.huiyi.service.PatientService patientService;
    private final com.huiyi.service.MaterialService materialService;
    private final com.huiyi.service.CityService cityService;
    private final com.huiyi.service.SaleService saleService;

    private int nextId = 0;

    /**
     * 启动后自动构建知识库（异步，不阻塞启动）
     */
    @PostConstruct
    public void init() {
        new Thread(this::build, "kb-build").start();
    }

    public void build() {
        try {
            log.info("开始构建知识库...");
            vectorSearchService.clear();

            List<String> documents = new ArrayList<>();

            // 1. 医师信息
            List<Doctor> doctors = doctorService.list();
            List<Account> accounts = accountService.lambdaQuery()
                    .eq(Account::getUtype, "2").list();
            Map<Long, Account> accMap = accounts.stream()
                    .collect(Collectors.toMap(Account::getId, a -> a));
            List<DoctorLevel> levels = doctorLevelService.list();
            Map<Long, String> levelMap = levels.stream()
                    .collect(Collectors.toMap(DoctorLevel::getId, DoctorLevel::getName));
            for (Doctor d : doctors) {
                Account acc = accMap.get(d.getAccountId());
                String text = String.format("医师：%s，医院：%s，职称：%s，年龄：%d岁",
                        acc != null ? acc.getRealname() : "未知",
                        d.getHospital(),
                        levelMap.getOrDefault(d.getLevelId(), "未知"),
                        d.getAge() != null ? d.getAge() : 0);
                documents.add(text);
            }

            // 2. 药品信息
            List<Drug> drugs = drugService.list();
            for (Drug d : drugs) {
                String text = String.format("药品：%s，功效：%s，规格：%s",
                        d.getDrugName(), d.getDrugEffect(), d.getDrugInfo());
                documents.add(text);
            }

            // 3. 医保政策
            List<MedicalPolicy> mps = medicalPolicyService.list();
            for (MedicalPolicy p : mps) {
                String text = String.format("医保政策：%s，内容：%s", p.getTitle(), p.getMessage());
                documents.add(text);
            }

            // 4. 公司政策
            List<CompanyPolicy> cps = companyPolicyService.list();
            for (CompanyPolicy p : cps) {
                String text = String.format("医药公司政策：%s，内容：%s", p.getTitle(), p.getMessage());
                documents.add(text);
            }

            // 5. 医药公司
            List<DrugCompany> companies = drugCompanyService.list();
            for (DrugCompany c : companies) {
                String text = String.format("医药公司：%s，电话：%s",
                        c.getCompanyName(), c.getCompanyPhone());
                documents.add(text);
            }

            // 6. 患者统计
            long patientCount = patientService.count();
            long inHospital = patientService.lambdaQuery().eq(Patient::getState, 1).count();
            documents.add(String.format("患者统计：当前共有%d名患者，其中%d名在院治疗",
                    patientCount, inHospital));

            // 7. 必备材料
            List<Material> materials = materialService.list();
            for (Material m : materials) {
                String text = String.format("必备材料：%s，说明：%s", m.getTitle(), m.getMessage());
                documents.add(text);
            }

            // 8. 城市/销售地点
            List<City> cities = cityService.list();
            for (City c : cities) {
                documents.add(String.format("服务城市：%s", c.getCityName()));
            }
            long saleCount = saleService.count();
            documents.add(String.format("销售地点统计：共有%d个药店", saleCount));

            log.info("知识库文档数: {}", documents.size());

            // 构建 TF-IDF 向量化器
            TfIdfVectorizer vec = new TfIdfVectorizer();
            vec.fit(documents);
            vectorSearchService.setVectorizer(vec);
            log.info("词表大小: {}", vec.getVocabSize());

            // 将文档向量存入 Redis
            for (int i = 0; i < documents.size(); i++) {
                Map<Integer, Double> vector = vec.transform(documents.get(i));
                String source = determineSource(documents.get(i));
                vectorSearchService.store(i, documents.get(i), source, vector);
            }

            log.info("知识库构建完成，共 {} 条记录", documents.size());
        } catch (Exception e) {
            log.error("知识库构建失败", e);
        }
    }

    private String determineSource(String doc) {
        if (doc.contains("医师")) return "医师信息";
        if (doc.contains("药品")) return "药品信息";
        if (doc.contains("医保政策")) return "医保政策";
        if (doc.contains("医药公司政策")) return "公司政策";
        if (doc.contains("医药公司")) return "医药公司";
        if (doc.contains("患者统计")) return "患者统计";
        if (doc.contains("必备材料")) return "必备材料";
        if (doc.contains("服务城市")) return "城市信息";
        if (doc.contains("销售地点")) return "销售地点";
        return "其他";
    }
}
