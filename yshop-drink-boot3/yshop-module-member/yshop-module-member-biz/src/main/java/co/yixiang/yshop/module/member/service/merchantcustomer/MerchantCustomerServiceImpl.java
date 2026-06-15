package co.yixiang.yshop.module.member.service.merchantcustomer;

import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.StrUtil;
import co.yixiang.yshop.framework.common.enums.ShopCommonEnum;
import co.yixiang.yshop.framework.common.exception.ErrorCode;
import co.yixiang.yshop.framework.common.pojo.PageResult;
import co.yixiang.yshop.framework.mybatis.core.query.LambdaQueryWrapperX;
import co.yixiang.yshop.framework.security.core.util.SecurityFrameworkUtils;
import co.yixiang.yshop.module.member.controller.admin.merchantcustomer.vo.*;
import co.yixiang.yshop.module.member.controller.admin.userbill.vo.UserBillRespVO;
import co.yixiang.yshop.module.member.convert.userbill.UserBillConvert;
import co.yixiang.yshop.module.member.dal.dataobject.user.MemberUserDO;
import co.yixiang.yshop.module.member.dal.dataobject.userbill.UserBillDO;
import co.yixiang.yshop.module.member.dal.mysql.user.MemberUserMapper;
import co.yixiang.yshop.module.member.enums.BillDetailEnum;
import co.yixiang.yshop.module.order.controller.app.order.param.AppOrderParam;
import co.yixiang.yshop.module.member.service.userbill.UserBillService;
import co.yixiang.yshop.module.message.api.balance.BalanceChangeNoticeApi;
import co.yixiang.yshop.module.message.api.balance.dto.BalanceChangeNoticeReqDTO;
import co.yixiang.yshop.module.order.controller.admin.storeorder.vo.StoreOrderRespVO;
import co.yixiang.yshop.module.order.controller.app.order.vo.AppStoreOrderQueryVo;
import co.yixiang.yshop.module.order.dal.dataobject.storeorder.StoreOrderDO;
import co.yixiang.yshop.module.order.dal.mysql.storeorder.StoreOrderMapper;
import co.yixiang.yshop.module.order.enums.OrderLogEnum;
import co.yixiang.yshop.module.order.enums.PayTypeEnum;
import co.yixiang.yshop.module.order.service.storeorder.AppStoreOrderService;
import co.yixiang.yshop.module.order.service.storeorder.StoreOrderService;
import co.yixiang.yshop.module.product.controller.app.category.vo.AppCategoryRespVO;
import co.yixiang.yshop.module.product.controller.app.product.param.AppStoreProductQueryParam;
import co.yixiang.yshop.module.product.controller.app.product.vo.AppStoreProductRespVo;
import co.yixiang.yshop.module.product.service.storeproduct.AppStoreProductService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static co.yixiang.yshop.framework.common.exception.util.ServiceExceptionUtil.exception;
import static co.yixiang.yshop.module.member.enums.ErrorCodeConstants.USER_NOT_EXISTS;

@Service
@Validated
public class MerchantCustomerServiceImpl implements MerchantCustomerService {

    private static final ErrorCode MERCHANT_SHOP_NOT_BOUND = new ErrorCode(1004005100, "当前商家账号未绑定门店");
    private static final ErrorCode MERCHANT_CUSTOMER_FORBIDDEN = new ErrorCode(1004005101, "无权限访问该顾客数据");
    private static final ErrorCode MERCHANT_BALANCE_REASON_REQUIRED = new ErrorCode(1004005102, "请填写余额调整原因");
    private static final ErrorCode MERCHANT_BALANCE_AMOUNT_INVALID = new ErrorCode(1004005103, "余额调整金额必须大于0");
    private static final ErrorCode MERCHANT_ORDER_ITEMS_REQUIRED = new ErrorCode(1004005104, "请至少选择一个商品");
    private static final ErrorCode MERCHANT_ORDER_ITEMS_INVALID = new ErrorCode(1004005105, "商品明细参数不完整");
    private static final ErrorCode MERCHANT_ORDER_CREATE_FAILED = new ErrorCode(1004005106, "代客订单创建失败");

    @Resource
    private StoreOrderMapper storeOrderMapper;
    @Resource
    private MemberUserMapper memberUserMapper;
    @Resource
    private UserBillService userBillService;
    @Resource
    private BalanceChangeNoticeApi balanceChangeNoticeApi;
    @Resource
    private StoreOrderService storeOrderService;
    @Resource
    private AppStoreProductService appStoreProductService;
    @Resource
    private AppStoreOrderService appStoreOrderService;

    @Override
    public PageResult<MerchantCustomerRespVO> getMerchantCustomerPage(MerchantCustomerPageReqVO reqVO) {
        Long shopId = getRequiredShopId();
        List<Long> visibleUserIds = storeOrderMapper.selectVisibleUserIdsByShopId(shopId);
        if (visibleUserIds == null || visibleUserIds.isEmpty()) {
            return PageResult.empty();
        }

        LambdaQueryWrapperX<MemberUserDO> wrapper = new LambdaQueryWrapperX<MemberUserDO>()
                .in(MemberUserDO::getId, visibleUserIds)
                .orderByDesc(MemberUserDO::getId);
        if (StrUtil.isNotBlank(reqVO.getKeyword())) {
            wrapper.and(w -> w.like(MemberUserDO::getNickname, reqVO.getKeyword())
                    .or().like(MemberUserDO::getRealName, reqVO.getKeyword())
                    .or().like(MemberUserDO::getMobile, reqVO.getKeyword()));
        }

        PageResult<MemberUserDO> pageResult = memberUserMapper.selectPage(reqVO, wrapper);
        List<MerchantCustomerRespVO> list = pageResult.getList().stream()
                .map(this::convertCustomer)
                .collect(Collectors.toList());
        return new PageResult<>(list, pageResult.getTotal());
    }

    @Override
    public MerchantCustomerRespVO getMerchantCustomer(Long customerId) {
        MemberUserDO customer = getVisibleCustomer(customerId);
        return convertCustomer(customer);
    }

    @Override
    public PageResult<UserBillRespVO> getMerchantCustomerBillPage(MerchantCustomerBillPageReqVO reqVO) {
        getVisibleCustomer(reqVO.getCustomerId());

        Page<UserBillDO> page = new Page<>(reqVO.getPageNo(), reqVO.getPageSize());
        IPage<UserBillDO> result = userBillService.lambdaQuery()
                .eq(UserBillDO::getUid, reqVO.getCustomerId())
                .eq(UserBillDO::getCategory, BillDetailEnum.CATEGORY_1.getValue())
                .eq(UserBillDO::getStatus, ShopCommonEnum.IS_STATUS_1.getValue())
                .orderByDesc(UserBillDO::getId)
                .page(page);
        return new PageResult<>(UserBillConvert.INSTANCE.convertList(result.getRecords()), result.getTotal());
    }

    @Override
    public void updateMerchantCustomerBalance(MerchantCustomerBalanceUpdateReqVO reqVO) {
        MemberUserDO customer = getVisibleCustomer(reqVO.getCustomerId());
        if (StrUtil.isBlank(reqVO.getReason())) {
            throw exception(MERCHANT_BALANCE_REASON_REQUIRED);
        }
        BigDecimal amount = new BigDecimal(reqVO.getMoney());
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw exception(MERCHANT_BALANCE_AMOUNT_INVALID);
        }

        BigDecimal newMoney;
        String mark = "商家调整余额：" + reqVO.getReason();
        if (Objects.equals(reqVO.getPtype(), ShopCommonEnum.ADD_1.getValue())) {
            newMoney = NumberUtil.add(customer.getNowMoney(), amount);
            userBillService.income(customer.getId(), "商家增加余额", BillDetailEnum.CATEGORY_1.getValue(),
                    BillDetailEnum.TYPE_6.getValue(), amount.doubleValue(), newMoney.doubleValue(), mark, "");
        } else {
            newMoney = NumberUtil.sub(customer.getNowMoney(), amount);
            if (newMoney.compareTo(BigDecimal.ZERO) < 0) {
                newMoney = BigDecimal.ZERO;
            }
            userBillService.expend(customer.getId(), "商家扣减余额", BillDetailEnum.CATEGORY_1.getValue(),
                    BillDetailEnum.TYPE_7.getValue(), amount.doubleValue(), newMoney.doubleValue(), mark);
        }

        customer.setNowMoney(newMoney);
        memberUserMapper.updateById(customer);
        balanceChangeNoticeApi.notifyBalanceChange(new BalanceChangeNoticeReqDTO()
                .setUserId(customer.getId())
                .setBizType("merchant_adjust")
                .setBizTitle(Objects.equals(reqVO.getPtype(), ShopCommonEnum.ADD_1.getValue()) ? "商家增加余额" : "商家扣减余额")
                .setChangeDirection(reqVO.getPtype())
                .setChangeAmount(amount)
                .setBalance(newMoney)
                .setReason(mark)
                .setChangeTime(LocalDateTime.now()));
    }

    @Override
    public List<AppCategoryRespVO> getMerchantCustomerGoodsList(MerchantCustomerGoodsReqVO reqVO) {
        getVisibleCustomer(reqVO.getCustomerId());
        AppStoreProductQueryParam queryParam = new AppStoreProductQueryParam();
        queryParam.setShopId(getRequiredShopId().intValue());
        List<AppCategoryRespVO> categoryList = appStoreProductService.getGoodsList(queryParam);
        if (StrUtil.isBlank(reqVO.getKeyword())) {
            return categoryList;
        }

        String keyword = reqVO.getKeyword().trim();
        List<AppCategoryRespVO> filteredList = new ArrayList<>();
        for (AppCategoryRespVO category : categoryList) {
            List<AppStoreProductRespVo> goodsList = category.getGoodsList();
            if (goodsList == null || goodsList.isEmpty()) {
                continue;
            }
            List<AppStoreProductRespVo> filteredGoods = goodsList.stream()
                    .filter(goods -> StrUtil.containsIgnoreCase(goods.getStoreName(), keyword)
                            || StrUtil.containsIgnoreCase(goods.getKeyword(), keyword))
                    .collect(Collectors.toList());
            if (filteredGoods.isEmpty()) {
                continue;
            }
            AppCategoryRespVO newCategory = new AppCategoryRespVO();
            newCategory.setId(category.getId());
            newCategory.setParentId(category.getParentId());
            newCategory.setName(category.getName());
            newCategory.setPicUrl(category.getPicUrl());
            newCategory.setGoodsList(filteredGoods);
            filteredList.add(newCategory);
        }
        return filteredList;
    }

    @Override
    public PageResult<StoreOrderRespVO> getMerchantCustomerOrderPage(MerchantCustomerOrderPageReqVO reqVO) {
        Long shopId = getRequiredShopId();
        getVisibleCustomer(reqVO.getCustomerId());

        PageResult<StoreOrderDO> pageResult = storeOrderMapper.selectPage(reqVO,
                new LambdaQueryWrapperX<StoreOrderDO>()
                        .eq(StoreOrderDO::getShopId, shopId)
                        .eq(StoreOrderDO::getUid, reqVO.getCustomerId())
                        .ne(StoreOrderDO::getIsSystemDel, ShopCommonEnum.DELETE_1.getValue())
                        .orderByDesc(StoreOrderDO::getCreateTime));
        List<StoreOrderRespVO> list = pageResult.getList().stream()
                .map(order -> storeOrderService.getStoreOrder(order.getId()))
                .collect(Collectors.toList());
        return new PageResult<>(list, pageResult.getTotal());
    }

    @Override
    public StoreOrderRespVO getMerchantCustomerOrder(Long orderId) {
        StoreOrderRespVO order = storeOrderService.getStoreOrder(orderId);
        validateCustomerVisible(order.getUid());
        return order;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public StoreOrderRespVO createMerchantCustomerOrder(MerchantCustomerCreateOrderReqVO reqVO) {
        MemberUserDO customer = getVisibleCustomer(reqVO.getCustomerId());
        validateMerchantOrderItems(reqVO);

        AppOrderParam orderParam = buildMerchantOrderParam(customer, reqVO);
        Object orderIdObj = appStoreOrderService.createOrder(customer.getId(), orderParam).get("orderId");
        if (orderIdObj == null || StrUtil.isBlank(orderIdObj.toString())) {
            throw exception(MERCHANT_ORDER_CREATE_FAILED);
        }
        String orderId = orderIdObj.toString();

        appStoreOrderService.yuePay(orderId, customer.getId());
        appStoreOrderService.takeOrder(orderId, customer.getId());

        AppStoreOrderQueryVo orderInfo = appStoreOrderService.getOrderInfo(orderId, customer.getId());
        if (orderInfo == null) {
            throw exception(MERCHANT_ORDER_CREATE_FAILED);
        }
        return storeOrderService.getStoreOrder(orderInfo.getId());
    }

    private MemberUserDO getVisibleCustomer(Long customerId) {
        validateCustomerVisible(customerId);
        MemberUserDO customer = memberUserMapper.selectById(customerId);
        if (customer == null) {
            throw exception(USER_NOT_EXISTS);
        }
        return customer;
    }

    private void validateCustomerVisible(Long customerId) {
        Long shopId = getRequiredShopId();
        Long count = storeOrderMapper.countVisibleUserByShopId(shopId, customerId);
        if (count == null || count <= 0) {
            throw exception(MERCHANT_CUSTOMER_FORBIDDEN);
        }
    }

    private Long getRequiredShopId() {
        Long shopId = SecurityFrameworkUtils.getLoginUser().getShopId();
        if (shopId == null || shopId <= 0) {
            throw exception(MERCHANT_SHOP_NOT_BOUND);
        }
        return shopId;
    }

    private void validateMerchantOrderItems(MerchantCustomerCreateOrderReqVO reqVO) {
        if (reqVO.getProductId() == null || reqVO.getProductId().isEmpty()) {
            throw exception(MERCHANT_ORDER_ITEMS_REQUIRED);
        }
        if (reqVO.getSpec() == null || reqVO.getNumber() == null
                || reqVO.getProductId().size() != reqVO.getSpec().size()
                || reqVO.getProductId().size() != reqVO.getNumber().size()) {
            throw exception(MERCHANT_ORDER_ITEMS_INVALID);
        }
    }

    private AppOrderParam buildMerchantOrderParam(MemberUserDO customer, MerchantCustomerCreateOrderReqVO reqVO) {
        AppOrderParam orderParam = new AppOrderParam();
        orderParam.setAddressId("0");
        orderParam.setShopId(String.valueOf(getRequiredShopId()));
        orderParam.setMobile(StrUtil.blankToDefault(customer.getMobile(), ""));
        orderParam.setCouponId("0");
        orderParam.setOrderType(OrderLogEnum.ORDER_TAKE_IN.getValue());
        orderParam.setRemark(buildMerchantOrderRemark(reqVO.getRemark()));
        orderParam.setGettime(reqVO.getGettime() == null ? 0 : reqVO.getGettime());
        orderParam.setProductId(reqVO.getProductId());
        orderParam.setSpec(reqVO.getSpec());
        orderParam.setNumber(reqVO.getNumber());
        orderParam.setPayType(PayTypeEnum.YUE.getValue());
        return orderParam;
    }

    private String buildMerchantOrderRemark(String remark) {
        if (StrUtil.isBlank(remark)) {
            return "商家代客下单";
        }
        return "商家代客下单；" + remark.trim();
    }

    private MerchantCustomerRespVO convertCustomer(MemberUserDO customer) {
        MerchantCustomerRespVO respVO = new MerchantCustomerRespVO();
        respVO.setId(customer.getId());
        respVO.setNickname(customer.getNickname());
        respVO.setRealName(customer.getRealName());
        respVO.setMobile(customer.getMobile());
        respVO.setAvatar(customer.getAvatar());
        respVO.setNowMoney(customer.getNowMoney());
        respVO.setLevel(customer.getLevel());
        respVO.setPayCount(customer.getPayCount());
        respVO.setCreateTime(customer.getCreateTime());
        return respVO;
    }
}
