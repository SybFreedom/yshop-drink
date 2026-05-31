package co.yixiang.yshop.module.member.controller.admin.merchantcustomer.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 商家移动端顾客 Response VO")
@Data
public class MerchantCustomerRespVO {

    @Schema(description = "顾客ID", example = "1024")
    private Long id;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "真实姓名")
    private String realName;

    @Schema(description = "手机号")
    private String mobile;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "当前余额")
    private BigDecimal nowMoney;

    @Schema(description = "会员等级")
    private Integer level;

    @Schema(description = "购买次数")
    private Integer payCount;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
