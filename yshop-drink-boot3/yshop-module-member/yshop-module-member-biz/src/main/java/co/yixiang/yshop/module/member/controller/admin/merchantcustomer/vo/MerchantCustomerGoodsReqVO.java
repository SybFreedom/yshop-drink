package co.yixiang.yshop.module.member.controller.admin.merchantcustomer.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 商家移动端代客下单商品列表 Request VO")
@Data
public class MerchantCustomerGoodsReqVO {

    @Schema(description = "顾客ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "顾客ID不能为空")
    private Long customerId;

    @Schema(description = "商品关键字", example = "拿铁")
    private String keyword;
}
