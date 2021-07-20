package com.tgcs.ecp.orders.application.handler;

import com.tgcs.ecp.domain.common.valueobjects.CurrencyAmount;
import com.tgcs.ecp.domain.common.valueobjects.Metadata;
import com.tgcs.ecp.domain.common.valueobjects.MultilingualText;
import com.tgcs.ecp.domain.common.valueobjects.TranslationText;
import com.tgcs.ecp.framework.common.exception.NotFoundException;
import com.tgcs.ecp.orders.api.command.CancelOrderCommand;
import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.entities.OrderPayment;
import com.tgcs.ecp.orders.domain.entities.OrderPayments;
import com.tgcs.ecp.orders.domain.valueobjects.Tender;
import com.tgcs.ecp.orders.model.OrderDto;
import com.tgcs.ecp.orders.repository.OrdersRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;

public class CancelOrderCommandHandlerImplTest extends BaseHandlerTest
{
  private final Currency currencyEUR = Currency.getInstance("EUR");

  @MockBean
  private OrdersRepository repository;

  @Autowired
  private CancelOrderCommandHandlerImpl handler;

  @Test
  public void cancelOrderNotFoundTest()
  {
    when(repository.findById(any(), anyInt())).thenReturn(Optional.empty());

    var request = CancelOrderCommand.builder()
            .orderId("123")
            .entityVersion(1)
            .build();

    assertThatThrownBy(() -> handler.execute(request)).isInstanceOf(NotFoundException.class);
  }

  @Test
  public void cancelOrderOkTest()
  {
    when(repository.findById(any(), anyInt())).thenReturn(Optional.of(Order.newBuilder().orderId("123").currency(currencyEUR).build()));
    when(repository.save(any())).then(returnsFirstArg());

    var request = CancelOrderCommand.builder()
            .orderId("123")
            .entityVersion(1)
            .build();

    var response = handler.execute(request);
    assertThat(response).isNotNull();

    var orderDto = response.getOrderDto();
    assertThat(orderDto).isNotNull();
    assertThat(orderDto.getOrderState()).isEqualByComparingTo(OrderDto.OrderStateEnum.CANCELLED);
  }

  @Test
  public void cancelOrderPaymentVoidedTest()
  {
    var orderId = "123";
    var orderPaymentId = "66";
    var tenderId = "1234";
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

    order.voidOrderPayment(orderPayment.getId());

    when(repository.findById(any(), anyInt())).thenReturn(Optional.of(Order.newBuilder().orderId(orderId).currency(currencyEUR).build()));
    when(repository.save(any())).then(returnsFirstArg());

    var request = CancelOrderCommand.builder()
            .orderId(orderId)
            .entityVersion(1)
            .build();

    var response = handler.execute(request);
    assertThat(response).isNotNull();

    var orderDto = response.getOrderDto();
    assertThat(orderDto).isNotNull();
    assertThat(orderDto.getOrderState()).isEqualByComparingTo(OrderDto.OrderStateEnum.CANCELLED);
  }
}
