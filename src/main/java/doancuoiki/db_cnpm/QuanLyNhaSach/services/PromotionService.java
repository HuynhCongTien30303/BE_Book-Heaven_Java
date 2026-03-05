package doancuoiki.db_cnpm.QuanLyNhaSach.services;


import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Product;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Promotion;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.request.ReqCreatePromotionDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResPromotionDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResultPaginationDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.repository.PromotionRepository;
import doancuoiki.db_cnpm.QuanLyNhaSach.util.BeanUtils;
import doancuoiki.db_cnpm.QuanLyNhaSach.util.SecurityUtil;
import doancuoiki.db_cnpm.QuanLyNhaSach.util.error.AppException;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.SneakyThrows;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
public class PromotionService {
    private final PromotionRepository promotionRepository;

    @SneakyThrows
    public ResPromotionDTO fetchPromotionById(Long id){
        Optional<Promotion> promotionOptional = promotionRepository.findById(id);
        if(promotionOptional.isEmpty()){
            throw new AppException("Khuyến mãi không tồn tại");
        }
        Promotion promotion = promotionOptional.get();
        ResPromotionDTO res = new ResPromotionDTO();
        BeanUtils.copyProperties(promotion, res);
        return res;
    }

    public ResultPaginationDTO getAllPromotions( Specification<Promotion> spec, Pageable pageable) {
        Specification<Promotion> finalSpec = spec.and((root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("isDeleted"), 0)
        );
        Page<Promotion> page = promotionRepository.findAll(spec, pageable);
        ResultPaginationDTO rs = new ResultPaginationDTO();
        ResultPaginationDTO.Meta meta = new ResultPaginationDTO.Meta();
        meta.setPage(pageable.getPageNumber() + 1);
        meta.setPageSize(pageable.getPageSize());
        meta.setPages(page.getTotalPages());
        meta.setTotal(page.getTotalElements());
        rs.setMeta(meta);
        rs.setResult(page.getContent());
        return rs;
    }

    @SneakyThrows
    public ResPromotionDTO createPromotion(ReqCreatePromotionDTO req) {
        if(req.getCode() != null){
            Promotion promotion = promotionRepository.findByCode(req.getCode());
            if(promotion != null){
                throw new AppException("Mã khuyến mãi đã tồn tại");
            }
        }

        if(req.getCode() == null){
            req.setCode(genarateCodePromotion());
        }
        Promotion promotion = new Promotion();
        BeanUtils.copyProperties(req, promotion);
        promotion = promotionRepository.save(promotion);
        ResPromotionDTO res = new ResPromotionDTO();
        BeanUtils.copyProperties(promotion, res);
        return res;
    }

    private String genarateCodePromotion() {
        int length = 6;
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder code = new StringBuilder();
        java.util.Random random = new java.util.Random();
        for (int i = 0; i < length; i++) {
            code.append(chars.charAt(random.nextInt(chars.length())));
        }
        return code.toString();
    }

    @SneakyThrows
    public ResPromotionDTO updatePromotions(Long id, Promotion reqPromotion)
    {
        Optional<Promotion> promotionOptional = promotionRepository.findById(id);
        if(promotionOptional.isEmpty()){
            throw new AppException("Khuyến mãi không tồn tại");
        }
        Promotion promotions = promotionOptional.get();
        if(StringUtils.isBlank(reqPromotion.getCode()))
            promotions.setCode(genarateCodePromotion());
        promotions.setUpdatedAt(Instant.now());
        promotions.setUpdatedBy(SecurityUtil.getCurrentUserLogin().toString());
        if(reqPromotion.getName() != null){
            promotions.setName(reqPromotion.getName());
        }
        if(reqPromotion.getPromotionValue() != null){
            promotions.setPromotionValue(reqPromotion.getPromotionValue());
        }
        if(reqPromotion.getStatus() != null){
            promotions.setStatus(reqPromotion.getStatus());
        }
        if(reqPromotion.getMaxPromotionValue() != null){
            promotions.setIsMaxPromotionValue(true);
            promotions.setMaxPromotionValue(reqPromotion.getMaxPromotionValue());
        }
        if(reqPromotion.getOrderMinValue() != null){
            promotions.setOrderMinValue(reqPromotion.getOrderMinValue());
        }

        if(reqPromotion.getStartDate() != null){
            promotions.setStartDate(reqPromotion.getStartDate());
        }

        if(reqPromotion.getEndDate() != null){
            promotions.setEndDate(reqPromotion.getEndDate());
        }

        if(reqPromotion.getQtyLimit() != null){
            promotions.setQtyLimit(reqPromotion.getQtyLimit());
        }

        if(reqPromotion.getNote() != null){
            promotions.setNote(reqPromotion.getNote());
        }

        if(reqPromotion.getIsOncePerCustomer() != null){
            promotions.setIsOncePerCustomer(reqPromotion.getIsOncePerCustomer());
        }
        promotions = promotionRepository.save(promotions);
        ResPromotionDTO res = new ResPromotionDTO();
        BeanUtils.copyProperties(promotions, res);
        return res;
    }

    public void deletePromotion(Long id) throws AppException {
        Optional<Promotion> promotionOptional = promotionRepository.findById(id);
        if(promotionOptional.isEmpty()){
            throw new AppException("Khuyến mãi không tồn tại");
        }
        Promotion promotion = promotionOptional.get();
        promotion.setIsDeleted(1);
        promotion.setDeletedAt(Instant.now());
        String currentUser = SecurityUtil.getCurrentUserLogin().isPresent()
                ? SecurityUtil.getCurrentUserLogin().get()
                : "";
        promotion.setDeletedBy(currentUser);
        promotionRepository.save(promotion);
    }
}
