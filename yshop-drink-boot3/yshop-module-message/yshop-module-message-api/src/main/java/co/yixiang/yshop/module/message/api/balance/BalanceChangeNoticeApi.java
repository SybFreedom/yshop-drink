package co.yixiang.yshop.module.message.api.balance;

import co.yixiang.yshop.module.message.api.balance.dto.BalanceChangeNoticeReqDTO;

import jakarta.validation.Valid;

/**
 * 会员余额变动通知 API
 */
public interface BalanceChangeNoticeApi {

    /**
     * 发送余额变动通知
     *
     * @param reqDTO 通知请求
     */
    void notifyBalanceChange(@Valid BalanceChangeNoticeReqDTO reqDTO);

}
