package com.bot.dto.request;

import com.bot.entity.MethodEntity;
import com.bot.entity.ServerEntity;
import com.bot.entity.SubscriptionEntity;
import com.bot.entity.TransactionQrCodePixEntity;

public record PaymentCreateReqDto(

        ServerEntity server,

        SubscriptionEntity subscription,

        MethodEntity method,

        TransactionQrCodePixEntity transactionQrCodePix

) {
}
