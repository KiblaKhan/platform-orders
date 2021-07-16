package com.tgcs.ecp.orders.application.handler;

import com.tgcs.ecp.domain.common.valueobjects.CurrencyAmount;
import com.tgcs.ecp.domain.common.valueobjects.Metadata;
import com.tgcs.ecp.domain.common.valueobjects.MultilingualText;
import com.tgcs.ecp.domain.common.valueobjects.TranslationText;
import com.tgcs.ecp.framework.common.exception.NotFoundException;
import com.tgcs.ecp.items.domain.aggregate.CatalogItem;
import com.tgcs.ecp.model.common.CurrencyAmountDto;
import com.tgcs.ecp.orders.api.command.AddPaymentToOrderCommand;
import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.entities.OrderItems;
import com.tgcs.ecp.orders.domain.entities.OrderPayment;
import com.tgcs.ecp.orders.domain.entities.OrderPayments;
import com.tgcs.ecp.orders.domain.factory.OrderPaymentFactory;
import com.tgcs.ecp.orders.domain.valueobjects.Tender;
import com.tgcs.ecp.orders.repository.OrdersRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class AddPaymentToOrderCommandHandlerImplTest extends BaseHandlerTest
{
  private final Currency currencyEUR = Currency.getInstance("EUR");

  @MockBean
  private OrdersRepository repository;

  @MockBean
  private OrderPaymentFactory factory;

  @Autowired
  private AddPaymentToOrderCommandHandlerImpl handler;

  @Test
  public void addPaymentToOrderOkayTest()
  {
    String catalogId = "66";
    String orderId = "123";
    String itemId = "1";
    String paymentId = "99";
    String tenderId = "1234";
    String currencyCode = "EUR";
    BigDecimal amount = BigDecimal.TEN;

    Map<String, TranslationText> mapTranslationText = new HashMap<>();
    mapTranslationText.put("en", new TranslationText("en", "System generated tender"));

    var catalogItem = CatalogItem
            .newBuilder()
            .catalogId(catalogId)
            .catalogItemId(itemId)
            .build();

    var orderItem = OrderItem.newBuilder()
            .orderItemId("1")
            .catalogItem(catalogItem)
            .currency(currencyEUR)
            .build();

    var orderItems = new OrderItems(currencyEUR);

    orderItems.addOrderItem(orderItem);

    var order = Order.newBuilder()
                            .orderId(orderId)
                            .items(orderItems)
                            .metadata(Metadata.newBuilder().build())
                            .currency(currencyEUR)
                            .build();

    var tender = Tender.newBuilder()
            .tenderId(tenderId)
            .currencyCode(currencyCode)
            .description(MultilingualText.newBuilder()
                    .translations(mapTranslationText)
                    .build())
            .build();

    var authorizedAmount = new CurrencyAmount(Currency.getInstance(tender.getCurrencyCode()), amount);

    var authorizedAmountDto = CurrencyAmountDto.builder()
            .currencyCode(currencyCode)
            .amount(amount)
            .build();

    var orderPayment = OrderPayment.newBuilder()
            .orderPaymentId(paymentId)
            .tender(tender)
            .authorizedAmount(authorizedAmount)
            .build();

    OrderPayments orderPayments = new OrderPayments(currencyEUR);
    orderPayments.addPayment(orderPayment);

    var order2 = Order.newBuilder()
            .orderId(orderId)
            .items(orderItems)
            .metadata(Metadata.newBuilder().entityVersion(2).build())
            .payments(orderPayments)
            .currency(currencyEUR)
            .build();

    when(repository.findById(any(), anyInt())).thenReturn(Optional.of(order));
    when(factory.create(anyString(), any())).thenReturn(orderPayment);
    when(repository.save(any())).then(returnsFirstArg());

    var request = AddPaymentToOrderCommand.builder()
            .orderId(orderId)
            .entityVersion(2)
            .tenderId(tenderId)
            .authorizedAmount(authorizedAmountDto)
            .build();

    var response = handler.execute(request);
    assertNotNull(response);
    assertNotNull(response.getOrderDto());
    var orderDto = response.getOrderDto();
    assertEquals(paymentId, orderDto.getPayments().get(0).getOrderPaymentId());
    assertEquals(amount, orderDto.getPayments().get(0).getAuthorizedAmount().getAmount());
  }

  @Test
  public void addPaymentToOrderNotFoundTest()
  {
    String tenderId = "1234";
    String orderId = "66";
    var authorizedAmountDto = CurrencyAmountDto.builder()
            .currencyCode("EUR")
            .amount(BigDecimal.ONE)
            .build();

    var request = AddPaymentToOrderCommand.builder()
            .orderId(orderId)
            .entityVersion(2)
            .tenderId(tenderId)
            .authorizedAmount(authorizedAmountDto)
            .build();

    when(repository.findById(any())).thenReturn(Optional.empty());
    assertThrows(NotFoundException.class, () -> handler.execute(request));
  }
}
