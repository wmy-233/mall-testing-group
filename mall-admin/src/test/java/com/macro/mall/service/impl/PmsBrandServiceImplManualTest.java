package com.macro.mall.service.impl;

import com.github.pagehelper.PageHelper;
import com.macro.mall.dto.PmsBrandParam;
import com.macro.mall.mapper.PmsBrandMapper;
import com.macro.mall.mapper.PmsProductMapper;
import com.macro.mall.model.PmsBrand;
import com.macro.mall.model.PmsBrandExample;
import com.macro.mall.model.PmsProduct;
import com.macro.mall.model.PmsProductExample;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * {@link PmsBrandServiceImpl} 单元测试。
 *
 * <p>只使用 Mockito 隔离 Mapper，不启动 Spring 容器。</p>
 */
@ExtendWith(MockitoExtension.class)
class PmsBrandServiceImplManualTest {

    @Mock
    private PmsBrandMapper brandMapper;

    @Mock
    private PmsProductMapper productMapper;

    @InjectMocks
    private PmsBrandServiceImpl brandService;

    @AfterEach
    void clearPageHelper() {
        PageHelper.clearPage();
    }

    @Test
    @DisplayName("listAllBrand 返回 Mapper 查询结果")
    void listAllBrandShouldReturnMapperResult() {
        List<PmsBrand> brands = Arrays.asList(new PmsBrand(), new PmsBrand());
        when(brandMapper.selectByExample(any(PmsBrandExample.class))).thenReturn(brands);

        List<PmsBrand> result = brandService.listAllBrand();

        assertThat(result).isSameAs(brands);
    }

    @Test
    @DisplayName("createBrand 首字母为空时取名称第一个字符")
    void createBrandShouldFillFirstLetterWhenBlank() {
        PmsBrandParam param = new PmsBrandParam();
        param.setName("华为");
        param.setFirstLetter("");
        param.setSort(1);
        param.setFactoryStatus(1);
        param.setShowStatus(1);
        param.setLogo("http://localhost/huawei.png");
        when(brandMapper.insertSelective(any(PmsBrand.class))).thenReturn(1);

        int result = brandService.createBrand(param);

        ArgumentCaptor<PmsBrand> captor = ArgumentCaptor.forClass(PmsBrand.class);
        verify(brandMapper).insertSelective(captor.capture());
        PmsBrand saved = captor.getValue();
        assertThat(result).isEqualTo(1);
        assertThat(saved.getName()).isEqualTo("华为");
        assertThat(saved.getFirstLetter()).isEqualTo("华");
        assertThat(saved.getSort()).isEqualTo(1);
        assertThat(saved.getShowStatus()).isEqualTo(1);
    }

    @Test
    @DisplayName("createBrand 保留调用方传入的首字母")
    void createBrandShouldKeepProvidedFirstLetter() {
        PmsBrandParam param = new PmsBrandParam();
        param.setName("Xiaomi");
        param.setFirstLetter("X");
        when(brandMapper.insertSelective(any(PmsBrand.class))).thenReturn(1);

        brandService.createBrand(param);

        ArgumentCaptor<PmsBrand> captor = ArgumentCaptor.forClass(PmsBrand.class);
        verify(brandMapper).insertSelective(captor.capture());
        assertThat(captor.getValue().getFirstLetter()).isEqualTo("X");
    }

    @Test
    @DisplayName("updateBrand 同步商品表品牌名称并更新品牌")
    void updateBrandShouldSyncProductBrandName() {
        PmsBrandParam param = new PmsBrandParam();
        param.setName("小米");
        param.setFirstLetter("X");
        when(productMapper.updateByExampleSelective(any(PmsProduct.class), any(PmsProductExample.class)))
                .thenReturn(3);
        when(brandMapper.updateByPrimaryKeySelective(any(PmsBrand.class))).thenReturn(1);

        int result = brandService.updateBrand(9L, param);

        ArgumentCaptor<PmsProduct> productCaptor = ArgumentCaptor.forClass(PmsProduct.class);
        ArgumentCaptor<PmsBrand> brandCaptor = ArgumentCaptor.forClass(PmsBrand.class);
        verify(productMapper).updateByExampleSelective(productCaptor.capture(), any(PmsProductExample.class));
        verify(brandMapper).updateByPrimaryKeySelective(brandCaptor.capture());

        assertThat(result).isEqualTo(1);
        assertThat(productCaptor.getValue().getBrandName()).isEqualTo("小米");
        assertThat(brandCaptor.getValue().getId()).isEqualTo(9L);
        assertThat(brandCaptor.getValue().getName()).isEqualTo("小米");
    }

    @Test
    @DisplayName("updateBrand 首字母为空时同样自动补齐")
    void updateBrandShouldFillFirstLetterWhenBlank() {
        PmsBrandParam param = new PmsBrandParam();
        param.setName("格力");
        param.setFirstLetter(null);
        when(brandMapper.updateByPrimaryKeySelective(any(PmsBrand.class))).thenReturn(1);

        brandService.updateBrand(10L, param);

        ArgumentCaptor<PmsBrand> captor = ArgumentCaptor.forClass(PmsBrand.class);
        verify(brandMapper).updateByPrimaryKeySelective(captor.capture());
        assertThat(captor.getValue().getFirstLetter()).isEqualTo("格");
    }

    @Test
    @DisplayName("deleteBrand 按主键删除")
    void deleteBrandByIdShouldDelegateToMapper() {
        when(brandMapper.deleteByPrimaryKey(3L)).thenReturn(1);

        assertThat(brandService.deleteBrand(3L)).isEqualTo(1);
    }

    @Test
    @DisplayName("deleteBrand 按 ID 集合批量删除")
    void deleteBrandByIdsShouldDelegateToMapper() {
        List<Long> ids = Arrays.asList(1L, 2L, 3L);
        when(brandMapper.deleteByExample(any(PmsBrandExample.class))).thenReturn(3);

        assertThat(brandService.deleteBrand(ids)).isEqualTo(3);
    }

    @Test
    @DisplayName("listBrand 携带关键字和显示状态查询")
    void listBrandShouldPassFilters() {
        PmsBrand brand = new PmsBrand();
        when(brandMapper.selectByExample(any(PmsBrandExample.class)))
                .thenReturn(Collections.singletonList(brand));

        List<PmsBrand> result = brandService.listBrand("手机", 1, 2, 10);

        ArgumentCaptor<PmsBrandExample> captor = ArgumentCaptor.forClass(PmsBrandExample.class);
        verify(brandMapper).selectByExample(captor.capture());
        assertThat(result).hasSize(1);
        assertThat(captor.getValue().getOrderByClause()).isEqualTo("sort desc");
        assertThat(captor.getValue().getOredCriteria()).hasSize(1);
        assertThat(captor.getValue().getOredCriteria().get(0).getCriteria()).hasSize(2);
    }

    @Test
    @DisplayName("listBrand 无过滤条件时只保留排序")
    void listBrandWithoutFiltersShouldOnlyKeepOrderBy() {
        when(brandMapper.selectByExample(any(PmsBrandExample.class))).thenReturn(Collections.emptyList());

        List<PmsBrand> result = brandService.listBrand(null, null, 1, 10);

        ArgumentCaptor<PmsBrandExample> captor = ArgumentCaptor.forClass(PmsBrandExample.class);
        verify(brandMapper).selectByExample(captor.capture());
        assertThat(result).isEmpty();
        assertThat(captor.getValue().getOredCriteria()).hasSize(1);
        assertThat(captor.getValue().getOredCriteria().get(0).getCriteria()).isEmpty();
    }

    @Test
    @DisplayName("getBrand 按主键查询")
    void getBrandShouldDelegateToMapper() {
        PmsBrand brand = new PmsBrand();
        brand.setId(1L);
        when(brandMapper.selectByPrimaryKey(1L)).thenReturn(brand);

        assertThat(brandService.getBrand(1L)).isSameAs(brand);
    }

    @Test
    @DisplayName("updateShowStatus 更新显示状态")
    void updateShowStatusShouldUpdateStatus() {
        when(brandMapper.updateByExampleSelective(any(PmsBrand.class), any(PmsBrandExample.class)))
                .thenReturn(2);

        int result = brandService.updateShowStatus(Arrays.asList(1L, 2L), 0);

        ArgumentCaptor<PmsBrand> captor = ArgumentCaptor.forClass(PmsBrand.class);
        verify(brandMapper).updateByExampleSelective(captor.capture(), any(PmsBrandExample.class));
        assertThat(result).isEqualTo(2);
        assertThat(captor.getValue().getShowStatus()).isEqualTo(0);
    }

    @Test
    @DisplayName("updateFactoryStatus 更新厂家状态")
    void updateFactoryStatusShouldUpdateStatus() {
        when(brandMapper.updateByExampleSelective(any(PmsBrand.class), any(PmsBrandExample.class)))
                .thenReturn(2);

        int result = brandService.updateFactoryStatus(Arrays.asList(1L, 2L), 1);

        ArgumentCaptor<PmsBrand> captor = ArgumentCaptor.forClass(PmsBrand.class);
        verify(brandMapper).updateByExampleSelective(captor.capture(), any(PmsBrandExample.class));
        assertThat(result).isEqualTo(2);
        assertThat(captor.getValue().getFactoryStatus()).isEqualTo(1);
    }

    @Test
    @DisplayName("createBrand name=null 不应抛 NPE（先复现再修复）")
    void createBrandWithNullNameShouldNotThrowNpe() {
        PmsBrandParam param = new PmsBrandParam();
        param.setName(null);
        param.setFirstLetter("");
        when(brandMapper.insertSelective(any(PmsBrand.class))).thenReturn(1);

        int result = brandService.createBrand(param);

        ArgumentCaptor<PmsBrand> captor = ArgumentCaptor.forClass(PmsBrand.class);
        verify(brandMapper).insertSelective(captor.capture());
        assertThat(result).isEqualTo(1);
        assertThat(captor.getValue().getName()).isNull();
        assertThat(captor.getValue().getFirstLetter()).isNullOrEmpty();
    }

    @Test
    @DisplayName("updateBrand name=null 不应抛 NPE（先复现再修复）")
    void updateBrandWithNullNameShouldNotThrowNpe() {
        PmsBrandParam param = new PmsBrandParam();
        param.setName(null);
        param.setFirstLetter("");
        when(productMapper.updateByExampleSelective(any(PmsProduct.class), any(PmsProductExample.class)))
                .thenReturn(0);
        when(brandMapper.updateByPrimaryKeySelective(any(PmsBrand.class))).thenReturn(1);

        int result = brandService.updateBrand(11L, param);

        ArgumentCaptor<PmsBrand> captor = ArgumentCaptor.forClass(PmsBrand.class);
        verify(brandMapper).updateByPrimaryKeySelective(captor.capture());
        assertThat(result).isEqualTo(1);
        assertThat(captor.getValue().getId()).isEqualTo(11L);
        assertThat(captor.getValue().getFirstLetter()).isNullOrEmpty();
    }}
