package com.macro.mall.service.impl.ai;

import com.macro.mall.service.impl.PmsBrandServiceImpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.isA;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.macro.mall.dto.PmsBrandParam;
import com.macro.mall.mapper.PmsBrandMapper;
import com.macro.mall.mapper.PmsProductMapper;
import com.macro.mall.model.PmsBrand;
import com.macro.mall.model.PmsBrandExample;
import com.macro.mall.model.PmsProduct;
import com.macro.mall.model.PmsProductExample;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.aot.DisabledInAotMode;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ContextConfiguration(classes = {PmsBrandServiceImpl.class})
@DisabledInAotMode
@ExtendWith(SpringExtension.class)
class PmsBrandServiceImplDiffblueTest {
    @MockitoBean
    private PmsBrandMapper pmsBrandMapper;

    @Autowired
    private PmsBrandServiceImpl pmsBrandServiceImpl;

    @MockitoBean
    private PmsProductMapper pmsProductMapper;

    /**
     * Test {@link PmsBrandServiceImpl#listAllBrand()}.
     *
     * <p>Method under test: {@link PmsBrandServiceImpl#listAllBrand()}
     */
    @Test
    @DisplayName("Test listAllBrand()")
    @Tag("MaintainedByDiffblue")
    void testListAllBrand() {
        // Arrange
        when(pmsBrandMapper.selectByExample(Mockito.<PmsBrandExample>any()))
                .thenReturn(new ArrayList<>());

        // Act
        List<PmsBrand> actualListAllBrandResult = pmsBrandServiceImpl.listAllBrand();

        // Assert
        verify(pmsBrandMapper).selectByExample(isA(PmsBrandExample.class));
        assertTrue(actualListAllBrandResult.isEmpty());
    }

    /**
     * Test {@link PmsBrandServiceImpl#createBrand(PmsBrandParam)}.
     *
     * <ul>
     *   <li>Given empty string.
     *   <li>When {@link PmsBrandParam} (default constructor) FirstLetter is empty string.
     * </ul>
     *
     * <p>Method under test: {@link PmsBrandServiceImpl#createBrand(PmsBrandParam)}
     */
    @Test
    @DisplayName(
            "Test createBrand(PmsBrandParam); given empty string; when PmsBrandParam (default constructor) FirstLetter is empty string")
    @Tag("MaintainedByDiffblue")
    void testCreateBrand_givenEmptyString_whenPmsBrandParamFirstLetterIsEmptyString() {
        // Arrange
        when(pmsBrandMapper.insertSelective(Mockito.<PmsBrand>any())).thenReturn(1);

        PmsBrandParam pmsBrandParam = new PmsBrandParam();
        pmsBrandParam.setBigPic("Big Pic");
        pmsBrandParam.setBrandStory("Brand Story");
        pmsBrandParam.setFactoryStatus(3);
        pmsBrandParam.setFirstLetter("");
        pmsBrandParam.setLogo("Logo");
        pmsBrandParam.setName("Name");
        pmsBrandParam.setShowStatus(1);
        pmsBrandParam.setSort(1);

        // Act
        int actualCreateBrandResult = pmsBrandServiceImpl.createBrand(pmsBrandParam);

        // Assert
        verify(pmsBrandMapper).insertSelective(isA(PmsBrand.class));
        assertEquals(1, actualCreateBrandResult);
    }

    /**
     * Test {@link PmsBrandServiceImpl#createBrand(PmsBrandParam)}.
     *
     * <ul>
     *   <li>Given {@code First Letter}.
     *   <li>When {@link PmsBrandParam} (default constructor) FirstLetter is {@code First Letter}.
     * </ul>
     *
     * <p>Method under test: {@link PmsBrandServiceImpl#createBrand(PmsBrandParam)}
     */
    @Test
    @DisplayName(
            "Test createBrand(PmsBrandParam); given 'First Letter'; when PmsBrandParam (default constructor) FirstLetter is 'First Letter'")
    @Tag("MaintainedByDiffblue")
    void testCreateBrand_givenFirstLetter_whenPmsBrandParamFirstLetterIsFirstLetter() {
        // Arrange
        when(pmsBrandMapper.insertSelective(Mockito.<PmsBrand>any())).thenReturn(1);

        PmsBrandParam pmsBrandParam = new PmsBrandParam();
        pmsBrandParam.setBigPic("Big Pic");
        pmsBrandParam.setBrandStory("Brand Story");
        pmsBrandParam.setFactoryStatus(3);
        pmsBrandParam.setFirstLetter("First Letter");
        pmsBrandParam.setLogo("Logo");
        pmsBrandParam.setName("Name");
        pmsBrandParam.setShowStatus(1);
        pmsBrandParam.setSort(1);

        // Act
        int actualCreateBrandResult = pmsBrandServiceImpl.createBrand(pmsBrandParam);

        // Assert
        verify(pmsBrandMapper).insertSelective(isA(PmsBrand.class));
        assertEquals(1, actualCreateBrandResult);
    }

    /**
     * Test {@link PmsBrandServiceImpl#updateBrand(Long, PmsBrandParam)}.
     *
     * <ul>
     *   <li>Given empty string.
     *   <li>When {@link PmsBrandParam} (default constructor) FirstLetter is empty string.
     * </ul>
     *
     * <p>Method under test: {@link PmsBrandServiceImpl#updateBrand(Long, PmsBrandParam)}
     */
    @Test
    @DisplayName(
            "Test updateBrand(Long, PmsBrandParam); given empty string; when PmsBrandParam (default constructor) FirstLetter is empty string")
    @Tag("MaintainedByDiffblue")
    void testUpdateBrand_givenEmptyString_whenPmsBrandParamFirstLetterIsEmptyString() {
        // Arrange
        when(pmsBrandMapper.updateByPrimaryKeySelective(Mockito.<PmsBrand>any())).thenReturn(1);
        when(pmsProductMapper.updateByExampleSelective(
                Mockito.<PmsProduct>any(), Mockito.<PmsProductExample>any()))
                .thenReturn(1);

        PmsBrandParam pmsBrandParam = new PmsBrandParam();
        pmsBrandParam.setBigPic("Big Pic");
        pmsBrandParam.setBrandStory("Brand Story");
        pmsBrandParam.setFactoryStatus(3);
        pmsBrandParam.setFirstLetter("");
        pmsBrandParam.setLogo("Logo");
        pmsBrandParam.setName("Name");
        pmsBrandParam.setShowStatus(1);
        pmsBrandParam.setSort(1);

        // Act
        int actualUpdateBrandResult = pmsBrandServiceImpl.updateBrand(1L, pmsBrandParam);

        // Assert
        verify(pmsBrandMapper).updateByPrimaryKeySelective(isA(PmsBrand.class));
        verify(pmsProductMapper)
                .updateByExampleSelective(isA(PmsProduct.class), isA(PmsProductExample.class));
        assertEquals(1, actualUpdateBrandResult);
    }

    /**
     * Test {@link PmsBrandServiceImpl#updateBrand(Long, PmsBrandParam)}.
     *
     * <ul>
     *   <li>Given {@code First Letter}.
     *   <li>When {@link PmsBrandParam} (default constructor) FirstLetter is {@code First Letter}.
     * </ul>
     *
     * <p>Method under test: {@link PmsBrandServiceImpl#updateBrand(Long, PmsBrandParam)}
     */
    @Test
    @DisplayName(
            "Test updateBrand(Long, PmsBrandParam); given 'First Letter'; when PmsBrandParam (default constructor) FirstLetter is 'First Letter'")
    @Tag("MaintainedByDiffblue")
    void testUpdateBrand_givenFirstLetter_whenPmsBrandParamFirstLetterIsFirstLetter() {
        // Arrange
        when(pmsBrandMapper.updateByPrimaryKeySelective(Mockito.<PmsBrand>any())).thenReturn(1);
        when(pmsProductMapper.updateByExampleSelective(
                Mockito.<PmsProduct>any(), Mockito.<PmsProductExample>any()))
                .thenReturn(1);

        PmsBrandParam pmsBrandParam = new PmsBrandParam();
        pmsBrandParam.setBigPic("Big Pic");
        pmsBrandParam.setBrandStory("Brand Story");
        pmsBrandParam.setFactoryStatus(3);
        pmsBrandParam.setFirstLetter("First Letter");
        pmsBrandParam.setLogo("Logo");
        pmsBrandParam.setName("Name");
        pmsBrandParam.setShowStatus(1);
        pmsBrandParam.setSort(1);

        // Act
        int actualUpdateBrandResult = pmsBrandServiceImpl.updateBrand(1L, pmsBrandParam);

        // Assert
        verify(pmsBrandMapper).updateByPrimaryKeySelective(isA(PmsBrand.class));
        verify(pmsProductMapper)
                .updateByExampleSelective(isA(PmsProduct.class), isA(PmsProductExample.class));
        assertEquals(1, actualUpdateBrandResult);
    }

    /**
     * Test {@link PmsBrandServiceImpl#deleteBrand(Long)} with {@code id}.
     *
     * <p>Method under test: {@link PmsBrandServiceImpl#deleteBrand(Long)}
     */
    @Test
    @DisplayName("Test deleteBrand(Long) with 'id'")
    @Tag("MaintainedByDiffblue")
    void testDeleteBrandWithId() {
        // Arrange
        when(pmsBrandMapper.deleteByPrimaryKey(Mockito.<Long>any())).thenReturn(1);

        // Act
        int actualDeleteBrandResult = pmsBrandServiceImpl.deleteBrand(1L);

        // Assert
        verify(pmsBrandMapper).deleteByPrimaryKey(1L);
        assertEquals(1, actualDeleteBrandResult);
    }

    /**
     * Test {@link PmsBrandServiceImpl#deleteBrand(List)} with {@code ids}.
     *
     * <ul>
     *   <li>Given one.
     *   <li>When {@link ArrayList#ArrayList()} add one.
     *   <li>Then return one.
     * </ul>
     *
     * <p>Method under test: {@link PmsBrandServiceImpl#deleteBrand(List)}
     */
    @Test
    @DisplayName(
            "Test deleteBrand(List) with 'ids'; given one; when ArrayList() add one; then return one")
    @Tag("MaintainedByDiffblue")
    void testDeleteBrandWithIds_givenOne_whenArrayListAddOne_thenReturnOne() {
        // Arrange
        when(pmsBrandMapper.deleteByExample(Mockito.<PmsBrandExample>any())).thenReturn(1);

        ArrayList<Long> ids = new ArrayList<>();
        ids.add(1L);

        // Act
        int actualDeleteBrandResult = pmsBrandServiceImpl.deleteBrand(ids);

        // Assert
        verify(pmsBrandMapper).deleteByExample(isA(PmsBrandExample.class));
        assertEquals(1, actualDeleteBrandResult);
    }

    /**
     * Test {@link PmsBrandServiceImpl#deleteBrand(List)} with {@code ids}.
     *
     * <ul>
     *   <li>Given zero.
     *   <li>When {@link ArrayList#ArrayList()} add zero.
     *   <li>Then return one.
     * </ul>
     *
     * <p>Method under test: {@link PmsBrandServiceImpl#deleteBrand(List)}
     */
    @Test
    @DisplayName(
            "Test deleteBrand(List) with 'ids'; given zero; when ArrayList() add zero; then return one")
    @Tag("MaintainedByDiffblue")
    void testDeleteBrandWithIds_givenZero_whenArrayListAddZero_thenReturnOne() {
        // Arrange
        when(pmsBrandMapper.deleteByExample(Mockito.<PmsBrandExample>any())).thenReturn(1);

        ArrayList<Long> ids = new ArrayList<>();
        ids.add(0L);
        ids.add(1L);

        // Act
        int actualDeleteBrandResult = pmsBrandServiceImpl.deleteBrand(ids);

        // Assert
        verify(pmsBrandMapper).deleteByExample(isA(PmsBrandExample.class));
        assertEquals(1, actualDeleteBrandResult);
    }

    /**
     * Test {@link PmsBrandServiceImpl#deleteBrand(List)} with {@code ids}.
     *
     * <ul>
     *   <li>When {@link ArrayList#ArrayList()}.
     *   <li>Then return one.
     * </ul>
     *
     * <p>Method under test: {@link PmsBrandServiceImpl#deleteBrand(List)}
     */
    @Test
    @DisplayName("Test deleteBrand(List) with 'ids'; when ArrayList(); then return one")
    @Tag("MaintainedByDiffblue")
    void testDeleteBrandWithIds_whenArrayList_thenReturnOne() {
        // Arrange
        when(pmsBrandMapper.deleteByExample(Mockito.<PmsBrandExample>any())).thenReturn(1);

        // Act
        int actualDeleteBrandResult = pmsBrandServiceImpl.deleteBrand(new ArrayList<>());

        // Assert
        verify(pmsBrandMapper).deleteByExample(isA(PmsBrandExample.class));
        assertEquals(1, actualDeleteBrandResult);
    }

    /**
     * Test {@link PmsBrandServiceImpl#listBrand(String, Integer, int, int)}.
     *
     * <ul>
     *   <li>When {@code Keyword}.
     * </ul>
     *
     * <p>Method under test: {@link PmsBrandServiceImpl#listBrand(String, Integer, int, int)}
     */
    @Test
    @DisplayName("Test listBrand(String, Integer, int, int); when 'Keyword'")
    @Tag("MaintainedByDiffblue")
    void testListBrand_whenKeyword() {
        // Arrange
        when(pmsBrandMapper.selectByExample(Mockito.<PmsBrandExample>any()))
                .thenReturn(new ArrayList<>());

        // Act
        List<PmsBrand> actualListBrandResult = pmsBrandServiceImpl.listBrand("Keyword", null, 10, 3);

        // Assert
        verify(pmsBrandMapper).selectByExample(isA(PmsBrandExample.class));
        assertTrue(actualListBrandResult.isEmpty());
    }

    /**
     * Test {@link PmsBrandServiceImpl#listBrand(String, Integer, int, int)}.
     *
     * <ul>
     *   <li>When {@code Keyword}.
     * </ul>
     *
     * <p>Method under test: {@link PmsBrandServiceImpl#listBrand(String, Integer, int, int)}
     */
    @Test
    @DisplayName("Test listBrand(String, Integer, int, int); when 'Keyword'")
    @Tag("MaintainedByDiffblue")
    void testListBrand_whenKeyword2() {
        // Arrange
        when(pmsBrandMapper.selectByExample(Mockito.<PmsBrandExample>any()))
                .thenReturn(new ArrayList<>());

        // Act
        List<PmsBrand> actualListBrandResult = pmsBrandServiceImpl.listBrand("Keyword", 1, 10, 3);

        // Assert
        verify(pmsBrandMapper).selectByExample(isA(PmsBrandExample.class));
        assertTrue(actualListBrandResult.isEmpty());
    }

    /**
     * Test {@link PmsBrandServiceImpl#listBrand(String, Integer, int, int)}.
     *
     * <ul>
     *   <li>When {@code null}.
     * </ul>
     *
     * <p>Method under test: {@link PmsBrandServiceImpl#listBrand(String, Integer, int, int)}
     */
    @Test
    @DisplayName("Test listBrand(String, Integer, int, int); when 'null'")
    @Tag("MaintainedByDiffblue")
    void testListBrand_whenNull() {
        // Arrange
        when(pmsBrandMapper.selectByExample(Mockito.<PmsBrandExample>any()))
                .thenReturn(new ArrayList<>());

        // Act
        List<PmsBrand> actualListBrandResult = pmsBrandServiceImpl.listBrand(null, 1, 10, 3);

        // Assert
        verify(pmsBrandMapper).selectByExample(isA(PmsBrandExample.class));
        assertTrue(actualListBrandResult.isEmpty());
    }

    /**
     * Test {@link PmsBrandServiceImpl#getBrand(Long)}.
     *
     * <p>Method under test: {@link PmsBrandServiceImpl#getBrand(Long)}
     */
    @Test
    @DisplayName("Test getBrand(Long)")
    @Tag("MaintainedByDiffblue")
    void testGetBrand() {
        // Arrange
        PmsBrand pmsBrand = new PmsBrand();
        pmsBrand.setBigPic("Big Pic");
        pmsBrand.setBrandStory("Brand Story");
        pmsBrand.setFactoryStatus(3);
        pmsBrand.setFirstLetter("First Letter");
        pmsBrand.setId(1L);
        pmsBrand.setLogo("Logo");
        pmsBrand.setName("Name");
        pmsBrand.setProductCommentCount(3);
        pmsBrand.setProductCount(3);
        pmsBrand.setShowStatus(1);
        pmsBrand.setSort(1);
        when(pmsBrandMapper.selectByPrimaryKey(Mockito.<Long>any())).thenReturn(pmsBrand);

        // Act
        PmsBrand actualBrand = pmsBrandServiceImpl.getBrand(1L);

        // Assert
        verify(pmsBrandMapper).selectByPrimaryKey(1L);
        assertSame(pmsBrand, actualBrand);
    }

    /**
     * Test {@link PmsBrandServiceImpl#updateShowStatus(List, Integer)}.
     *
     * <ul>
     *   <li>Given one.
     *   <li>When {@link ArrayList#ArrayList()} add one.
     *   <li>Then return one.
     * </ul>
     *
     * <p>Method under test: {@link PmsBrandServiceImpl#updateShowStatus(List, Integer)}
     */
    @Test
    @DisplayName(
            "Test updateShowStatus(List, Integer); given one; when ArrayList() add one; then return one")
    @Tag("MaintainedByDiffblue")
    void testUpdateShowStatus_givenOne_whenArrayListAddOne_thenReturnOne() {
        // Arrange
        when(pmsBrandMapper.updateByExampleSelective(
                Mockito.<PmsBrand>any(), Mockito.<PmsBrandExample>any()))
                .thenReturn(1);

        ArrayList<Long> ids = new ArrayList<>();
        ids.add(1L);

        // Act
        int actualUpdateShowStatusResult = pmsBrandServiceImpl.updateShowStatus(ids, 1);

        // Assert
        verify(pmsBrandMapper)
                .updateByExampleSelective(isA(PmsBrand.class), isA(PmsBrandExample.class));
        assertEquals(1, actualUpdateShowStatusResult);
    }

    /**
     * Test {@link PmsBrandServiceImpl#updateShowStatus(List, Integer)}.
     *
     * <ul>
     *   <li>Given zero.
     *   <li>When {@link ArrayList#ArrayList()} add zero.
     *   <li>Then return one.
     * </ul>
     *
     * <p>Method under test: {@link PmsBrandServiceImpl#updateShowStatus(List, Integer)}
     */
    @Test
    @DisplayName(
            "Test updateShowStatus(List, Integer); given zero; when ArrayList() add zero; then return one")
    @Tag("MaintainedByDiffblue")
    void testUpdateShowStatus_givenZero_whenArrayListAddZero_thenReturnOne() {
        // Arrange
        when(pmsBrandMapper.updateByExampleSelective(
                Mockito.<PmsBrand>any(), Mockito.<PmsBrandExample>any()))
                .thenReturn(1);

        ArrayList<Long> ids = new ArrayList<>();
        ids.add(0L);
        ids.add(1L);

        // Act
        int actualUpdateShowStatusResult = pmsBrandServiceImpl.updateShowStatus(ids, 1);

        // Assert
        verify(pmsBrandMapper)
                .updateByExampleSelective(isA(PmsBrand.class), isA(PmsBrandExample.class));
        assertEquals(1, actualUpdateShowStatusResult);
    }

    /**
     * Test {@link PmsBrandServiceImpl#updateShowStatus(List, Integer)}.
     *
     * <ul>
     *   <li>When {@link ArrayList#ArrayList()}.
     *   <li>Then return one.
     * </ul>
     *
     * <p>Method under test: {@link PmsBrandServiceImpl#updateShowStatus(List, Integer)}
     */
    @Test
    @DisplayName("Test updateShowStatus(List, Integer); when ArrayList(); then return one")
    @Tag("MaintainedByDiffblue")
    void testUpdateShowStatus_whenArrayList_thenReturnOne() {
        // Arrange
        when(pmsBrandMapper.updateByExampleSelective(
                Mockito.<PmsBrand>any(), Mockito.<PmsBrandExample>any()))
                .thenReturn(1);

        // Act
        int actualUpdateShowStatusResult = pmsBrandServiceImpl.updateShowStatus(new ArrayList<>(), 1);

        // Assert
        verify(pmsBrandMapper)
                .updateByExampleSelective(isA(PmsBrand.class), isA(PmsBrandExample.class));
        assertEquals(1, actualUpdateShowStatusResult);
    }

    /**
     * Test {@link PmsBrandServiceImpl#updateFactoryStatus(List, Integer)}.
     *
     * <ul>
     *   <li>Given one.
     *   <li>When {@link ArrayList#ArrayList()} add one.
     *   <li>Then return one.
     * </ul>
     *
     * <p>Method under test: {@link PmsBrandServiceImpl#updateFactoryStatus(List, Integer)}
     */
    @Test
    @DisplayName(
            "Test updateFactoryStatus(List, Integer); given one; when ArrayList() add one; then return one")
    @Tag("MaintainedByDiffblue")
    void testUpdateFactoryStatus_givenOne_whenArrayListAddOne_thenReturnOne() {
        // Arrange
        when(pmsBrandMapper.updateByExampleSelective(
                Mockito.<PmsBrand>any(), Mockito.<PmsBrandExample>any()))
                .thenReturn(1);

        ArrayList<Long> ids = new ArrayList<>();
        ids.add(1L);

        // Act
        int actualUpdateFactoryStatusResult = pmsBrandServiceImpl.updateFactoryStatus(ids, 3);

        // Assert
        verify(pmsBrandMapper)
                .updateByExampleSelective(isA(PmsBrand.class), isA(PmsBrandExample.class));
        assertEquals(1, actualUpdateFactoryStatusResult);
    }

    /**
     * Test {@link PmsBrandServiceImpl#updateFactoryStatus(List, Integer)}.
     *
     * <ul>
     *   <li>Given zero.
     *   <li>When {@link ArrayList#ArrayList()} add zero.
     *   <li>Then return one.
     * </ul>
     *
     * <p>Method under test: {@link PmsBrandServiceImpl#updateFactoryStatus(List, Integer)}
     */
    @Test
    @DisplayName(
            "Test updateFactoryStatus(List, Integer); given zero; when ArrayList() add zero; then return one")
    @Tag("MaintainedByDiffblue")
    void testUpdateFactoryStatus_givenZero_whenArrayListAddZero_thenReturnOne() {
        // Arrange
        when(pmsBrandMapper.updateByExampleSelective(
                Mockito.<PmsBrand>any(), Mockito.<PmsBrandExample>any()))
                .thenReturn(1);

        ArrayList<Long> ids = new ArrayList<>();
        ids.add(0L);
        ids.add(1L);

        // Act
        int actualUpdateFactoryStatusResult = pmsBrandServiceImpl.updateFactoryStatus(ids, 3);

        // Assert
        verify(pmsBrandMapper)
                .updateByExampleSelective(isA(PmsBrand.class), isA(PmsBrandExample.class));
        assertEquals(1, actualUpdateFactoryStatusResult);
    }

    /**
     * Test {@link PmsBrandServiceImpl#updateFactoryStatus(List, Integer)}.
     *
     * <ul>
     *   <li>When {@link ArrayList#ArrayList()}.
     *   <li>Then return one.
     * </ul>
     *
     * <p>Method under test: {@link PmsBrandServiceImpl#updateFactoryStatus(List, Integer)}
     */
    @Test
    @DisplayName("Test updateFactoryStatus(List, Integer); when ArrayList(); then return one")
    @Tag("MaintainedByDiffblue")
    void testUpdateFactoryStatus_whenArrayList_thenReturnOne() {
        // Arrange
        when(pmsBrandMapper.updateByExampleSelective(
                Mockito.<PmsBrand>any(), Mockito.<PmsBrandExample>any()))
                .thenReturn(1);

        // Act
        int actualUpdateFactoryStatusResult =
                pmsBrandServiceImpl.updateFactoryStatus(new ArrayList<>(), 3);

        // Assert
        verify(pmsBrandMapper)
                .updateByExampleSelective(isA(PmsBrand.class), isA(PmsBrandExample.class));
        assertEquals(1, actualUpdateFactoryStatusResult);
    }
}
