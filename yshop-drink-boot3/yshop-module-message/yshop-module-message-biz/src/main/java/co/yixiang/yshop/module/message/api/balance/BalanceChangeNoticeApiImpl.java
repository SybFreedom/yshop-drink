package co.yixiang.yshop.module.message.api.balance;

import cn.hutool.core.util.StrUtil;
import co.yixiang.yshop.module.member.api.user.dto.WechatUserDto;
import co.yixiang.yshop.module.member.dal.dataobject.user.MemberUserDO;
import co.yixiang.yshop.module.member.service.user.MemberUserService;
import co.yixiang.yshop.module.message.api.balance.dto.BalanceChangeNoticeReqDTO;
import co.yixiang.yshop.module.message.enums.WechatTempateEnum;
import co.yixiang.yshop.module.message.mq.producer.WeixinNoticeProducer;
import co.yixiang.yshop.module.system.api.sms.SmsSendApi;
import co.yixiang.yshop.module.system.api.sms.dto.send.SmsSendSingleToUserReqDTO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@Validated
@Slf4j
public class BalanceChangeNoticeApiImpl implements BalanceChangeNoticeApi {

    private static final String BALANCE_CHANGE_SMS_TEMPLATE = "member_balance_change";
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Resource
    private MemberUserService memberUserService;
    @Resource
    private WeixinNoticeProducer weixinNoticeProducer;
    @Resource
    private SmsSendApi smsSendApi;

    @Override
    public void notifyBalanceChange(BalanceChangeNoticeReqDTO reqDTO) {
        if (reqDTO == null || reqDTO.getUserId() == null) {
            return;
        }
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    doNotify(reqDTO);
                }
            });
            return;
        }
        doNotify(reqDTO);
    }

    private void doNotify(BalanceChangeNoticeReqDTO reqDTO) {
        MemberUserDO user = memberUserService.getById(reqDTO.getUserId());
        if (user == null) {
            log.warn("[doNotify][用户不存在][uid={}]", reqDTO.getUserId());
            return;
        }

        boolean queued = false;
        if (StrUtil.isNotBlank(user.getRoutineOpenid())) {
            weixinNoticeProducer.sendBalanceChangeMessage(reqDTO.getUserId(), WechatTempateEnum.SUBSCRIBE.getValue(),
                    reqDTO.getBizType(), reqDTO.getBizTitle(), reqDTO.getChangeDirection(),
                    toPlainString(reqDTO.getChangeAmount()), toPlainString(reqDTO.getBalance()),
                    formatTime(reqDTO.getChangeTime()), reqDTO.getReason(), reqDTO.getOrderId(), reqDTO.getSourceId());
            queued = true;
            log.info("[doNotify][已投递小程序余额通知][uid={}, bizType={}]", reqDTO.getUserId(), reqDTO.getBizType());
        } else {
            log.info("[doNotify][跳过小程序余额通知][uid={}, reason=no_routine_openid]", reqDTO.getUserId());
        }

        if (hasMpOpenid(user)) {
            weixinNoticeProducer.sendBalanceChangeMessage(reqDTO.getUserId(), WechatTempateEnum.TEMPLATES.getValue(),
                    reqDTO.getBizType(), reqDTO.getBizTitle(), reqDTO.getChangeDirection(),
                    toPlainString(reqDTO.getChangeAmount()), toPlainString(reqDTO.getBalance()),
                    formatTime(reqDTO.getChangeTime()), reqDTO.getReason(), reqDTO.getOrderId(), reqDTO.getSourceId());
            queued = true;
            log.info("[doNotify][已投递公众号余额通知][uid={}, bizType={}]", reqDTO.getUserId(), reqDTO.getBizType());
        } else {
            log.info("[doNotify][跳过公众号余额通知][uid={}, reason=no_mp_openid]", reqDTO.getUserId());
        }

        if (StrUtil.isNotBlank(user.getMobile())) {
            try {
                Long logId = smsSendApi.sendSingleSmsToMember(new SmsSendSingleToUserReqDTO()
                        .setUserId(reqDTO.getUserId())
                        .setMobile(user.getMobile())
                        .setTemplateCode(BALANCE_CHANGE_SMS_TEMPLATE)
                        .setTemplateParams(buildSmsParams(reqDTO)));
                queued = true;
                log.info("[doNotify][短信余额通知发送成功][uid={}, logId={}]", reqDTO.getUserId(), logId);
            } catch (Exception e) {
                log.error("[doNotify][短信余额通知发送失败][uid={}, templateCode={}]",
                        reqDTO.getUserId(), BALANCE_CHANGE_SMS_TEMPLATE, e);
            }
        } else {
            log.info("[doNotify][跳过短信余额通知][uid={}, reason=no_mobile]", reqDTO.getUserId());
        }

        if (!queued) {
            log.info("[doNotify][无可用余额通知渠道][uid={}, bizType={}]", reqDTO.getUserId(), reqDTO.getBizType());
        }
    }

    private Map<String, Object> buildSmsParams(BalanceChangeNoticeReqDTO reqDTO) {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("bizTitle", reqDTO.getBizTitle());
        params.put("changeAmount", buildSignedAmount(reqDTO.getChangeAmount(), reqDTO.getChangeDirection()));
        params.put("balance", toPlainString(reqDTO.getBalance()));
        params.put("changeTime", formatTime(reqDTO.getChangeTime()));
        params.put("reason", StrUtil.blankToDefault(reqDTO.getReason(), ""));
        params.put("orderId", StrUtil.blankToDefault(reqDTO.getOrderId(), ""));
        return params;
    }

    private boolean hasMpOpenid(MemberUserDO user) {
        WechatUserDto wechatUserDto = user.getWxProfile();
        return (wechatUserDto != null && StrUtil.isNotBlank(wechatUserDto.getOpenid()))
                || StrUtil.isNotBlank(user.getOpenid());
    }

    private String formatTime(LocalDateTime changeTime) {
        LocalDateTime targetTime = changeTime == null ? LocalDateTime.now() : changeTime;
        return TIME_FORMATTER.format(targetTime);
    }

    private String toPlainString(BigDecimal amount) {
        if (amount == null) {
            return "0";
        }
        return amount.stripTrailingZeros().toPlainString();
    }

    private String buildSignedAmount(BigDecimal amount, Integer changeDirection) {
        String prefix = changeDirection != null && changeDirection == 1 ? "+" : "-";
        return prefix + toPlainString(amount);
    }
}
