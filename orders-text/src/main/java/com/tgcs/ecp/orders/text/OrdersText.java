package com.tgcs.ecp.orders.text;

import com.tgcs.ecp.framework.common.text.TextKey;
import com.tgcs.ecp.framework.common.text.TextMessage;

// TODO: these texts should be generated based on some file format, see story B-62397.
public class OrdersText
{
  private static TextKey createKey(String code)
  {
    return new TextKey("orders", code);
  }

  public static TextMessage orderNotFound(Object orderId)
  {
    return TextMessage
        .newBuilder(createKey("order-not-found"), "Order with id ${orderId} could not be found.")
        .addPlaceholder("orderId", orderId)
        .build();
  }

  public static TextMessage tenderNotFound(Object tenderId)
  {
    return TextMessage
        .newBuilder(createKey("tender-not-found"), "Tender with id ${tenderId} could not be found.")
        .addPlaceholder("tenderId", tenderId)
        .build();
  }

  public static TextMessage itemNotFound(Object itemId)
  {
    return TextMessage
        .newBuilder(createKey("item-not-found"), "CatalogItem with id ${itemId} could not be found.")
        .addPlaceholder("itemId", itemId)
        .build();
  }

  public static TextMessage orderNotFullyPaid(Object orderId)
  {
    return TextMessage
        .newBuilder(createKey("order-not-fully-paid"), "Impossible to submit Order ${orderId}, Order is not paid off.")
        .addPlaceholder("orderId", orderId)
        .build();
  }

  public static TextMessage submitOrderInOtherState(Object orderId, Object state)
  {
    return TextMessage
        .newBuilder(createKey("order-submit-other-state"), "Impossible to submit Order ${orderId}, Order is in state ${state}.")
        .addPlaceholder("orderId", orderId)
        .addPlaceholder("state", state)
        .build();
  }

  public static TextMessage addPaymentOrderInOtherState(Object orderPaymentId, Object orderId, Object state)
  {
    return TextMessage
        .newBuilder(createKey("order-add-payment-other-state"), "Impossible to add OrderPayment ${orderPaymentId} to Order ${orderId}, Order is in state ${state}.")
        .addPlaceholder("orderPaymentId", orderPaymentId)
        .addPlaceholder("orderId", orderId)
        .addPlaceholder("state", state)
        .build();
  }

  public static TextMessage duplicateOrderPayment(Object orderPaymentId, Object orderId)
  {
    return TextMessage
        .newBuilder(createKey("duplicate-order-payment"), "OrderPayment ${orderPaymentId} already exists in Order ${orderId}.")
        .addPlaceholder("orderPaymentId", orderPaymentId)
        .addPlaceholder("orderId", orderId)
        .build();
  }

  public static TextMessage addItemOrderInOtherState(Object orderItemId, Object orderId, Object state)
  {
    return TextMessage
        .newBuilder(createKey("order-add-item-other-state"), "Impossible to add OrderItem ${orderItemId} to Order ${orderId}, Order is in state ${state}.")
        .addPlaceholder("orderItemId", orderItemId)
        .addPlaceholder("orderId", orderId)
        .addPlaceholder("state", state)
        .build();
  }

  public static TextMessage duplicateOrderItem(Object orderItemId, Object orderId)
  {
    return TextMessage
        .newBuilder(createKey("duplicate-order-item"), "OrderItem ${orderItemId} already exists in Order ${orderId}.")
        .addPlaceholder("orderItemId", orderItemId)
        .addPlaceholder("orderId", orderId)
        .build();
  }
}
