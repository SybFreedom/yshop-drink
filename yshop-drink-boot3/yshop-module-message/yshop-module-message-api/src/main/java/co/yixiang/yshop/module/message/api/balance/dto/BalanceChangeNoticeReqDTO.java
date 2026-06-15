package co.yixiang.yshop.module.message.api.balance.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 余额变动通知请求
 */
@Data
public class BalanceChangeNoticeReqDTO {

    /**
     * 用户编号
     */
    @NotNull(message = "用户编号不能为空")
    private Long userId;

    /**
     * 业务类型编码，例如 recharge、manual_adjust、order_pay、refund
     */
    @NotBlank(message = "业务类型不能为空")
    private String bizType;

    /**
     * 业务展示名称，例如 充值、余额支付
     */
    @NotBlank(message = "业务名称不能为空")
    private String bizTitle;

    /**
     * 变动方向：1 增加，0 扣减
     */
    @NotNull(message = "变动方向不能为空")
    private Integer changeDirection;

    /**
     * 变动金额
     */
    @NotNull(message = "变动金额不能为空")
    private BigDecimal changeAmount;

    /**
     * 变动后余额
     */
    @NotNull(message = "变动后余额不能为空")
    private BigDecimal balance;

    /**
     * 业务原因、备注或文案
     */
    private String reason;

    /**
     * 订单号
     */
    private String orderId;

    /**
     * 来源单号、流水号等
     */
    private String sourceId;

    /**
     * 变动时间
     */
    private LocalDateTime changeTime;

}
