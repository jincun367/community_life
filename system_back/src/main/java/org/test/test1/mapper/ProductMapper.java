package org.test.test1.mapper;

import org.apache.ibatis.annotations.*;
import org.test.test1.entity.Product;

import java.util.List;

@Mapper
public interface ProductMapper {

    @Insert("INSERT INTO product (title, description, price, category, image_url, seller_id, status, contact_type, contact_value) " +
            "VALUES (#{title}, #{description}, #{price}, #{category}, #{imageUrl}, #{sellerId}, #{status}, #{contactType}, #{contactValue})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Product product);

    @Select("SELECT id, title, description, price, category, image_url, seller_id, status, contact_type, contact_value, created_at " +
            "FROM product WHERE seller_id = #{sellerId} ORDER BY created_at DESC")
    List<Product> findBySellerId(@Param("sellerId") Integer sellerId);

    @Select("SELECT id, title, description, price, category, image_url, seller_id, status, contact_type, contact_value, created_at " +
            "FROM product WHERE status = '在售' ORDER BY created_at DESC")
    List<Product> findAllOnSale();

    @Select("SELECT id, title, description, price, category, image_url, seller_id, status, contact_type, contact_value, created_at " +
            "FROM product WHERE id = #{id}")
    Product findById(@Param("id") Integer id);

    @Update("UPDATE product SET status = '已删除' WHERE id = #{id}")
    int deleteById(@Param("id") Integer id);
}