package co.yixiang.yshop.module.member.controller.admin.merchantcustomer.vo;

import co.yixiang.yshop.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - 商家移动端顾客订单分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class MerchantCustomerOrderPageReqVO extends PageParam {

    @Schema(description = "顾客ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "顾客ID不能为空")
    private Long customerId;
}
