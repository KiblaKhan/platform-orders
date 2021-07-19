package com.tgcs.ecp.orders.application.handler;

import com.tgcs.ecp.domain.common.valueobjects.CurrencyAmount;
import com.tgcs.ecp.domain.common.valueobjects.Metadata;
import com.tgcs.ecp.domain.common.valueobjects.MultilingualText;
import com.tgcs.ecp.domain.common.valueobjects.TranslationText;
import com.tgcs.ecp.framework.common.exception.NotFoundException;
import com.tgcs.ecp.orders.api.command.VoidPaymentOnOrderCommand;
import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.entities.OrderPayment;
import com.tgcs.ecp.orders.domain.entities.OrderPayments;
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
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;

public class VoidPaymentOnOrderCommandHandlerImplTest extends BaseHandlerTest
{
  private final Currency currencyEUR = Currency.getInstance("EUR");

  @MockBean
  private OrdersRepository repository;

  @Autowired
  private VoidPaymentOnOrderCommandHandlerImpl handler;

  @Test
  public void voidPaymentFailedOnOrderNotFoundTest()
  {
    when(repository.findById(any())).thenReturn(Optional.empty());

    var request = VoidPaymentOnOrderCommand.builder()
            .orderId("123")
            .entityVersion(1)
            .orderPaymentId("456")
            .build();

    assertThrows(NotFoundException.class, () -> handler.execute(request));
  }

  @Test
  public void voidPaymentOkayTest()
  {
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

    var order = Order.newBuilder()
            .orderId(orderId)
            .metadata(Metadata.newBuilder().build())
            .payments(orderPayments)
            .currency(currencyEUR)
            .build();

    when(repository.findById(any(), anyInt())).thenReturn(Optional.of(order));
    when(repository.save(any())).then(returnsFirstArg());

    var request = VoidPaymentOnOrderCommand.builder()
            .orderId(orderId)
            .entityVersion(1)
            .orderPaymentId(orderPaymentId)
            .build();

    var response = handler.execute(request);

    assertNotNull(response);
    assertNotNull(response.getOrderDto());
    var orderDto = response.getOrderDto();
    assertNotNull(orderDto.getPayments().get(0));
    var voidedPayment = orderDto.getPayments().get(0);
    assertEquals(orderPaymentId, voidedPayment.getOrderPaymentId());
    assertEquals(amount, voidedPayment.getAuthorizedAmount().getAmount());
    assertTrue(voidedPayment.getVoided());
  }

}
