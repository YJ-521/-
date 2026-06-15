package com.example.secondhand.mapper;

import com.example.secondhand.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ProductMapper {
    int insert(Product product);
    Product findById(@Param("id") Long id);
    List<Product> findList(@Param("keyword") String keyword,
                           @Param("category") String category,
                           @Param("status") Integer status,
                           @Param("offset") int offset,
                           @Param("size") int size);
    int count(@Param("keyword") String keyword,
              @Param("category") String category,
              @Param("status") Integer status);
    List<Product> findByUserId(@Param("userId") Long userId);
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    int delete(@Param("id") Long id);
}
