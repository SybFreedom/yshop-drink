package co.yixiang.yshop.module.member.service.merchantcustomer;

import co.yixiang.yshop.framework.common.pojo.PageResult;
import co.yixiang.yshop.module.member.controller.admin.merchantcustomer.vo.*;
import co.yixiang.yshop.module.member.controller.admin.userbill.vo.UserBillRespVO;
import co.yixiang.yshop.module.order.controller.admin.storeorder.vo.StoreOrderRespVO;

public interface MerchantCustomerService {

    PageResult<MerchantCustomerRespVO> getMerchantCustomerPage(MerchantCustomerPageReqVO reqVO);

    MerchantCustomerRespVO getMerchantCustomer(Long customerId);

    PageResult<UserBillRespVO> getMerchantCustomerBillPage(MerchantCustomerBillPageReqVO reqVO);

    void updateMerchantCustomerBalance(MerchantCustomerBalanceUpdateReqVO reqVO);

    PageResult<StoreOrderRespVO> getMerchantCustomerOrderPage(MerchantCustomerOrderPageReqVO reqVO);

    StoreOrderRespVO getMerchantCustomerOrder(Long orderId);
}
