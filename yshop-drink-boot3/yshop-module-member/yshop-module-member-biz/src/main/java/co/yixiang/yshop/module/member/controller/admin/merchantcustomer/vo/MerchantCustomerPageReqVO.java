package co.yixiang.yshop.module.member.controller.admin.merchantcustomer.vo;

import co.yixiang.yshop.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - 商家移动端顾客分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class MerchantCustomerPageReqVO extends PageParam {

    @Schema(description = "关键词，匹配昵称/姓名/手机号", example = "138")
    private String keyword;

}
