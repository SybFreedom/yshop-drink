package co.yixiang.yshop.module.system.controller.admin.auth.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 登录 Response VO")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthLoginRespVO {

    @Schema(description = "用户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long userId;

    @Schema(description = "访问令牌", requiredMode = Schema.RequiredMode.REQUIRED, example = "happy")
    private String accessToken;

    @Schema(description = "刷新令牌", requiredMode = Schema.RequiredMode.REQUIRED, example = "nice")
    private String refreshToken;

    @Schema(description = "过期时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime expiresTime;

    @Schema(description = "移动工作台角色：customer=顾客，merchant=商家", example = "merchant")
    private String workspaceRole;

    @Schema(description = "用户类型，1=会员，2=管理员", example = "2")
    private Integer userType;

    @Schema(description = "商家门店编号", example = "1")
    private Long shopId;

    @Schema(description = "登录账号", example = "admin")
    private String username;

    @Schema(description = "用户昵称", example = "门店管理员")
    private String nickname;

    @Schema(description = "门店名称", example = "示例门店")
    private String shopName;

}
