package com.tgcs.ecp.orders.testhelpers;

import com.tgcs.ecp.domain.common.valueobjects.CurrencyAmount;
import com.tgcs.ecp.domain.common.valueobjects.Metadata;
import com.tgcs.ecp.domain.common.valueobjects.MultilingualText;
import com.tgcs.ecp.domain.common.valueobjects.TranslationText;
import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.entities.OrderPayment;
import com.tgcs.ecp.orders.domain.entities.OrderPayments;
import com.tgcs.ecp.orders.domain.valueobjects.Tender;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.HashMap;
import java.util.Map;

public class OrderForTestFactory {

  private static final Currency currencyEUR = Currency.getInstance("EUR");

  public static Order createOrderWithPayment(){
    String orderPaymentId = "66";
    String orderId = "123";
    String tenderId = "1234";
    Map<String, TranslationText> mapTranslationText = new HashMap<>();
    mapTranslationText.put("en", new TranslationText("en", "System generated tender"));
    BigDecimal amount = BigDecimal.TEN;

    var tender = Tender.newBuilder()
        .tenderId(tenderId)
        .currencyCode(currencyEUR.getCurrencyCode())
        .description(MultilingualText.newBuilder()
            .translations(mapTranslationText)
            .build())
        .build();

    var authorizedAmount = new CurrencyAmount(currencyEUR, amount);

    OrderPayment orderPayment = OrderPayment.newBuilder()
        .orderPaymentId(orderPaymentId)
        .authorizedAmount(authorizedAmount)
        .tender(tender)
        .build();

    OrderPayments orderPayments = new OrderPayments(currencyEUR);
    orderPayments.addPayment(orderPayment);

    return Order.newBuilder()
        .orderId(orderId)
        .metadata(Metadata.newBuilder().build())
        .payments(orderPayments)
        .currency(currencyEUR)
        .build();

  }
}
