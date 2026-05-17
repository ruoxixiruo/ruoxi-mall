package com.ruoximall.module.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoximall.common.exception.BusinessException;
import com.ruoximall.module.product.dto.ProductVO;
import com.ruoximall.module.product.entity.Category;
import com.ruoximall.module.product.entity.Product;
import com.ruoximall.module.product.entity.ProductImage;
import com.ruoximall.module.product.entity.UserFavorite;
import com.ruoximall.module.product.mapper.CategoryMapper;
import com.ruoximall.module.product.mapper.ProductImageMapper;
import com.ruoximall.module.product.mapper.ProductMapper;
import com.ruoximall.module.product.mapper.UserFavoriteMapper;
import com.ruoximall.module.product.service.FavoriteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FavoriteServiceImpl implements FavoriteService {

    private final UserFavoriteMapper favoriteMapper;
    private final ProductMapper productMapper;
    private final ProductImageMapper imageMapper;
    private final CategoryMapper categoryMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggle(Long userId, Long productId) {
        Product p = productMapper.selectById(productId);
        if (p == null) throw new BusinessException(404, "商品不存在");

        UserFavorite exist = favoriteMapper.selectOne(
                new LambdaQueryWrapper<UserFavorite>()
                        .eq(UserFavorite::getUserId, userId)
                        .eq(UserFavorite::getProductId, productId));
        if (exist != null) {
            favoriteMapper.deleteById(exist.getId());
        } else {
            UserFavorite f = new UserFavorite();
            f.setUserId(userId);
            f.setProductId(productId);
            favoriteMapper.insert(f);
        }
    }

    @Override
    public boolean isFavorited(Long userId, Long productId) {
        return favoriteMapper.selectCount(
                new LambdaQueryWrapper<UserFavorite>()
                        .eq(UserFavorite::getUserId, userId)
                        .eq(UserFavorite::getProductId, productId)) > 0;
    }

    @Override
    public List<ProductVO> list(Long userId) {
        List<UserFavorite> favs = favoriteMapper.selectList(
                new LambdaQueryWrapper<UserFavorite>()
                        .eq(UserFavorite::getUserId, userId)
                        .orderByDesc(UserFavorite::getCreatedAt));

        Map<Long, String> catMap = categoryMapper.selectList(null).stream()
                .collect(Collectors.toMap(Category::getId, Category::getName));

        return favs.stream().map(f -> {
            Product p = productMapper.selectById(f.getProductId());
            ProductVO vo = new ProductVO();
            if (p != null) {
                vo.setId(p.getId());
                vo.setName(p.getName());
                vo.setPrice(p.getPrice());
                vo.setStock(p.getStock());
                vo.setImageUrl(p.getImageUrl());
                vo.setStatus(p.getStatus());
                vo.setCategoryName(catMap.getOrDefault(p.getCategoryId(), ""));
                List<ProductImage> images = imageMapper.selectList(
                        new LambdaQueryWrapper<ProductImage>()
                                .eq(ProductImage::getProductId, p.getId())
                                .orderByAsc(ProductImage::getSortOrder));
                vo.setImages(images.stream().map(img -> ProductVO.ImageVO.builder()
                        .imageUrl(img.getImageUrl()).build()).toList());
            } else {
                vo.setId(f.getProductId());
                vo.setName("商品已删除");
                vo.setStatus(0);
            }
            return vo;
        }).toList();
    }

    @Override
    public void remove(Long userId, Long productId) {
        favoriteMapper.delete(new LambdaQueryWrapper<UserFavorite>()
                .eq(UserFavorite::getUserId, userId)
                .eq(UserFavorite::getProductId, productId));
    }
}
