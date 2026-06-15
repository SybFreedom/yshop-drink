package co.yixiang.yshop.module.member.controller.admin.merchantcustomer.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - 商家移动端代客下单 Request VO")
@Data
public class MerchantCustomerCreateOrderReqVO {

    @Schema(description = "顾客ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "顾客ID不能为空")
    private Long customerId;

    @Schema(description = "商品ID列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "商品不能为空")
    private List<String> productId;

    @Schema(description = "规格列表，使用 | 分隔多规格值", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "规格不能为空")
    private List<String> spec;

    @Schema(description = "数量列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "数量不能为空")
    private List<String> number;

    @Schema(description = "取餐时间，单位分钟", example = "0")
    private Integer gettime;

    @Schema(description = "订单备注", example = "少冰")
    @Size(max = 200, message = "备注长度不能超过200")
    private String remark;
}
