package com.hmdp.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.hmdp.dto.Result;
import com.hmdp.entity.Shop;
import com.hmdp.entity.ShopType;
import com.hmdp.mapper.ShopTypeMapper;
import com.hmdp.service.IShopTypeService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

import java.util.ArrayList;
import java.util.List;

import static com.hmdp.utils.RedisConstants.CACHE_SHOP_LIST_KEY;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author 虎哥
 * @since 2021-12-22
 */
@Service
public class ShopTypeServiceImpl extends ServiceImpl<ShopTypeMapper, ShopType> implements IShopTypeService {

    @Resource
    private StringRedisTemplate stringRedisTemplate;

//    // 法一：redis使用string类型
//    @Override
//    public Result queryTypeList() {
//        String shopListJson = stringRedisTemplate.opsForValue().get(CACHE_SHOP_LIST_KEY);
//        // 尝试从redis中找，找到了
//        if (StrUtil.isNotBlank(shopListJson)) {
//            List<ShopType> shopTypeList = JSONUtil.toList(shopListJson, ShopType.class);
//            return Result.ok(shopTypeList);
//        }
//        // 从数据库中找
//        List<ShopType> shopTypeList = query()
//                .orderByAsc("sort").list();
//        // 数据库找不到（返回shopTypeList为空）
//        if (CollectionUtil.isEmpty(shopTypeList)) {
//            return Result.fail("错误，店铺列表为空");
//        }
//        // 数据库找到了，存redis
//        String shopListJsonStr = JSONUtil.toJsonStr(shopTypeList);
//        stringRedisTemplate.opsForValue().set(CACHE_SHOP_LIST_KEY, shopListJsonStr);
//        return Result.ok(shopTypeList);
//    }

    // 法二：redis使用list类型
    @Override
    public Result queryTypeList() {
        List<String> shopTypeList_redis = stringRedisTemplate.opsForList().range(CACHE_SHOP_LIST_KEY, 0, -1);
        // 尝试从redis中找，找到了
        if (shopTypeList_redis != null && CollectionUtil.isNotEmpty(shopTypeList_redis)) {
            List<ShopType> shopTypeList = new ArrayList<>();
            for (String s : shopTypeList_redis) {
                ShopType shopType = JSONUtil.toBean(s, ShopType.class);
                shopTypeList.add(shopType);
            }
            return Result.ok(shopTypeList);
        }
        // 从数据库中找
        List<ShopType> shopTypeList = query()
                .orderByAsc("sort").list();
        // 数据库找不到（返回shopTypeList为空）
        if (CollectionUtil.isEmpty(shopTypeList)) {
            return Result.fail("错误，店铺列表为空");
        }
        // 数据库找到了，存redis
        List<String> shopTypeListJsonStr = new ArrayList<>();
        for (ShopType s : shopTypeList) {
            shopTypeListJsonStr.add(JSONUtil.toJsonStr(s));
        }
        stringRedisTemplate.opsForList().rightPushAll(CACHE_SHOP_LIST_KEY, shopTypeListJsonStr);

        return Result.ok(shopTypeList);
    }


}
