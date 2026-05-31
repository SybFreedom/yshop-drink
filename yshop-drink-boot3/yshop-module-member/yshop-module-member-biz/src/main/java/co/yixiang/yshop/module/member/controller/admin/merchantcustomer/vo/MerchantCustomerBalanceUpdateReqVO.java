package co.yixiang.yshop.module.member.controller.admin.merchantcustomer.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 商家移动端顾客余额调整 Request VO")
@Data
public class MerchantCustomerBalanceUpdateReqVO {

    @Schema(description = "顾客ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "顾客ID不能为空")
    private Long customerId;

    @Schema(description = "余额操作类型：1增加，0扣减", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "余额操作类型不能为空")
    private Integer ptype;

    @Schema(description = "金额", requiredMode = Schema.RequiredMode.REQUIRED, example = "20")
    @NotBlank(message = "金额不能为空")
    private String money;

    @Schema(description = "操作原因或备注", requiredMode = Schema.RequiredMode.REQUIRED, example = "门店补偿")
    @NotBlank(message = "操作原因不能为空")
    private String reason;
}
