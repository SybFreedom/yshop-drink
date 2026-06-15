package co.yixiang.yshop.module.member.controller.admin.merchantcustomer;

import co.yixiang.yshop.framework.common.pojo.CommonResult;
import co.yixiang.yshop.framework.common.pojo.PageResult;
import co.yixiang.yshop.module.member.controller.admin.merchantcustomer.vo.*;
import co.yixiang.yshop.module.member.controller.admin.userbill.vo.UserBillRespVO;
import co.yixiang.yshop.module.member.service.merchantcustomer.MerchantCustomerService;
import co.yixiang.yshop.module.order.controller.admin.storeorder.vo.StoreOrderRespVO;
import co.yixiang.yshop.module.product.controller.app.category.vo.AppCategoryRespVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static co.yixiang.yshop.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 商家移动端顾客")
@RestController
@RequestMapping("/member/merchant-customer")
@Validated
public class MerchantCustomerController {

    @Resource
    private MerchantCustomerService merchantCustomerService;

    @GetMapping("/page")
    @Operation(summary = "获得商家移动端顾客分页")
    public CommonResult<PageResult<MerchantCustomerRespVO>> getMerchantCustomerPage(@Valid MerchantCustomerPageReqVO reqVO) {
        return success(merchantCustomerService.getMerchantCustomerPage(reqVO));
    }

    @GetMapping("/get")
    @Operation(summary = "获得商家移动端顾客详情")
    public CommonResult<MerchantCustomerRespVO> getMerchantCustomer(
            @RequestParam("id") @Parameter(description = "顾客ID", required = true) Long id) {
        return success(merchantCustomerService.getMerchantCustomer(id));
    }

    @GetMapping("/bill-page")
    @Operation(summary = "获得商家移动端顾客余额流水分页")
    public CommonResult<PageResult<UserBillRespVO>> getMerchantCustomerBillPage(@Valid MerchantCustomerBillPageReqVO reqVO) {
        return success(merchantCustomerService.getMerchantCustomerBillPage(reqVO));
    }

    @PutMapping("/balance")
    @Operation(summary = "调整商家移动端顾客余额")
    public CommonResult<Boolean> updateMerchantCustomerBalance(@RequestBody @Valid MerchantCustomerBalanceUpdateReqVO reqVO) {
        merchantCustomerService.updateMerchantCustomerBalance(reqVO);
        return success(true);
    }

    @GetMapping("/goods-list")
    @Operation(summary = "获得商家移动端代客下单商品列表")
    public CommonResult<List<AppCategoryRespVO>> getMerchantCustomerGoodsList(@Valid MerchantCustomerGoodsReqVO reqVO) {
        return success(merchantCustomerService.getMerchantCustomerGoodsList(reqVO));
    }

    @GetMapping("/order-page")
    @Operation(summary = "获得商家移动端顾客订单分页")
    public CommonResult<PageResult<StoreOrderRespVO>> getMerchantCustomerOrderPage(@Valid MerchantCustomerOrderPageReqVO reqVO) {
        return success(merchantCustomerService.getMerchantCustomerOrderPage(reqVO));
    }

    @GetMapping("/order-detail")
    @Operation(summary = "获得商家移动端顾客订单详情")
    public CommonResult<StoreOrderRespVO> getMerchantCustomerOrder(
            @RequestParam("id") @Parameter(description = "订单ID", required = true) Long id) {
        return success(merchantCustomerService.getMerchantCustomerOrder(id));
    }

    @PostMapping("/assisted-order")
    @Operation(summary = "创建商家移动端代客余额订单")
    public CommonResult<StoreOrderRespVO> createMerchantCustomerOrder(
            @RequestBody @Valid MerchantCustomerCreateOrderReqVO reqVO) {
        return success(merchantCustomerService.createMerchantCustomerOrder(reqVO));
    }
}
