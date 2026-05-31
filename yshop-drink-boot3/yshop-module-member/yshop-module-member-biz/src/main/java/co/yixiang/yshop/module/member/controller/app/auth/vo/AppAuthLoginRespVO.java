package co.yixiang.yshop.module.member.controller.app.auth.vo;

import co.yixiang.yshop.module.member.controller.app.user.vo.AppUserQueryVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Schema(description = "用户 APP - 登录 Response VO")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppAuthLoginRespVO {

    @Schema(description = "用户编号", required = true, example = "1024")
    private Long userId;

    @Schema(description = "访问令牌", required = true, example = "happy")
    private String accessToken;

    @Schema(description = "刷新令牌", required = true, example = "nice")
    private String refreshToken;

    @Schema(description = "过期时间", required = true)
    private LocalDateTime expiresTime;

    private String openId;

    private AppUserQueryVo userInfo;

    private Boolean isActive;

    @Schema(description = "移动工作台角色：customer=顾客，merchant=商家", example = "customer")
    private String workspaceRole;

    @Schema(description = "用户类型，1=会员，2=管理员", example = "1")
    private Integer userType;

    @Schema(description = "商家门店编号，顾客登录为空", example = "1")
    private Long shopId;

}
