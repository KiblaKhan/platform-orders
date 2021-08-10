package com.tgcs.ecp.orders.domain.validation;

import com.tgcs.ecp.domain.common.valueobjects.CurrencyAmount;
import com.tgcs.ecp.framework.common.exception.EcpException;
import com.tgcs.ecp.framework.common.exception.MissingInputException;
import com.tgcs.ecp.items.domain.aggregate.CatalogItem;
import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.valueobjects.OrderItemInputAttributes;
import com.tgcs.ecp.orders.text.OrdersText;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Currency;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class OrderValidationServiceImplTest
{
  private final OrderValidationService orderValidationService = new OrderValidationServiceImpl();
  private final Currency currencyEUR = Currency.getInstance("EUR");
  
  @Test
  public void validateOrderItemOkayTest()
  {
    var order = Order.newBuilder()
            .orderId("66")
            .currency(currencyEUR)
            .build();

    var catalogItem = CatalogItem.newBuilder()
            .catalogItemId("123")
            .catalogId("1")
            .priceEntryRequired(true)
            .build();

    var orderItem = OrderItem.newBuilder()
            .orderItemId("123")
            .catalogItem(catalogItem)
            .unitPrice(new CurrencyAmount(currencyEUR, BigDecimal.valueOf(6.66)))
            .currency(currencyEUR)
            .build();

    assertNotNull(orderItem);

    assertDoesNotThrow(() -> orderValidationService.validateAddOrderItemToOrder(order, orderItem));
  }

  @Test
  public void validateOrderItemPriceRequiredWithNoPrice()
  {
    var order = Order.newBuilder()
            .orderId("66")
            .currency(currencyEUR)
            .build();

    var catalogItem = CatalogItem.newBuilder()
            .catalogItemId("123")
            .catalogId("1")
            .priceEntryRequired(true)
            .unitPrice(new CurrencyAmount(currencyEUR, BigDecimal.valueOf(6.66)))
            .build();

    var orderItem = OrderItem.newBuilder()
            .orderItemId("123")
            .catalogItem(catalogItem)
            .currency(currencyEUR)
            .build();

    MissingInputException exception = assertThrows(MissingInputException.class, () -> orderValidationService.validateAddOrderItemToOrder(order, orderItem));
    assertEquals(OrdersText.priceRequiredUserMessage(), exception.getMissingInputs().get(OrderItemInputAttributes.InputAttributesKeys.UNIT_PRICE.getValue()).getPrompt());
  }

  @Test
  public void validateOrderItemPriceNotRequired()
  {
    var order = Order.newBuilder()
            .orderId("66")
            .currency(currencyEUR)
            .build();

    var catalogItem = CatalogItem.newBuilder()
            .catalogItemId("123")
            .catalogId("1")
            .priceEntryRequired(false)
            .build();

    var orderItem = OrderItem.newBuilder()
            .orderItemId("123")
            .catalogItem(catalogItem)
            .unitPrice(new CurrencyAmount(currencyEUR, BigDecimal.valueOf(6.66)))
            .currency(currencyEUR)
            .build();

    assertDoesNotThrow(() -> orderValidationService.validateAddOrderItemToOrder(order, orderItem));
  }

  @Test
  public void validateItemPriceNullPriceTest()
  {
    var order = Order.newBuilder()
            .orderId("66")
            .currency(currencyEUR)
            .build();

    var catalogItem = CatalogItem.newBuilder()
            .catalogItemId("123")
            .catalogId("1")
            .build();

    var orderItem = OrderItem.newBuilder()
            .orderItemId("123")
            .catalogItem(catalogItem)
            .currency(currencyEUR)
            .build();

    EcpException ecpException = assertThrows(EcpException.class, () -> orderValidationService.validateAddOrderItemToOrder(order, orderItem));

    assertThat(ecpException.getTextMessage().getDefaultMessage()).isEqualTo("Impossible to add item to order, price is undefined.");
    assertThat(ecpException.getTextMessage().getKey().getCode()).isEqualTo("order-add-item-price-null");
  }

}
