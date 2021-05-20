package com.tgcs.ecp.orders.application.handler;

import com.tgcs.ecp.orders.api.command.AddPaymentToOrderCommand;
import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.api.OrdersDomainService;
import com.tgcs.ecp.orders.domain.api.TenderService;
import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.entities.OrderItems;
import com.tgcs.ecp.orders.domain.entities.OrderPayment;
import com.tgcs.ecp.orders.domain.entities.OrderPayments;
import com.tgcs.ecp.orders.domain.factory.OrderPaymentFactory;
import com.tgcs.ecp.orders.domain.ids.CatalogId;
import com.tgcs.ecp.orders.domain.ids.ItemId;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.domain.ids.OrderItemId;
import com.tgcs.ecp.orders.domain.ids.OrderPaymentId;
import com.tgcs.ecp.orders.domain.ids.TenderId;
import com.tgcs.ecp.orders.domain.valueobjects.CatalogItem;
import com.tgcs.ecp.orders.domain.valueobjects.CurrencyAmount;
import com.tgcs.ecp.orders.domain.valueobjects.Metadata;
import com.tgcs.ecp.orders.domain.valueobjects.NLSText;
import com.tgcs.ecp.orders.domain.valueobjects.Tender;
import com.tgcs.ecp.orders.domain.valueobjects.TranslationText;
import com.tgcs.ecp.orders.mapper.OrderMapper;
import com.tgcs.ecp.orders.model.CurrencyAmountDto;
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
  @MockBean
  private OrdersDomainService service;

  @MockBean
  private OrdersRepository repository;

  @MockBean
  private TenderService tenderService;

  @MockBean
  private OrderPaymentFactory factory;

  @Autowired
  private OrderMapper mapper;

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
            .catalogId(new CatalogId(catalogId))
            .itemId(new ItemId(itemId))
            .build();

    var orderItem = OrderItem.newBuilder()
            .orderItemId(new OrderItemId("1"))
            .catalogItem(catalogItem)
            .build();

    var orderItems = new OrderItems();

    orderItems.addOrderItem(orderItem);

    var order = Order.newBuilder()
                            .orderId(new OrderId(orderId))
                            .items(orderItems)
                            .metadata(Metadata.newBuilder().build())
                            .build();

    var tender = Tender.newBuilder()
            .tenderId(new TenderId(tenderId))
            .currencyCode(currencyCode)
            .description(NLSText.newBuilder()
                    .translations(mapTranslationText)
                    .build())
            .build();

    var authorizedAmount = new CurrencyAmount(Currency.getInstance(tender.getCurrencyCode()), amount);

    var authorizedAmountDto = CurrencyAmountDto.builder()
            .currencyCode(currencyCode)
            .amount(amount)
            .build();

    var orderPayment = OrderPayment.newBuilder()
            .orderPaymentId(new OrderPaymentId(paymentId))
            .tender(tender)
            .authorizedAmount(authorizedAmount)
            .build();

    OrderPayments orderPayments = new OrderPayments();
    orderPayments.addPayment(orderPayment);

    var order2 = Order.newBuilder()
            .orderId(new OrderId(orderId))
            .items(orderItems)
            .metadata(Metadata.newBuilder().entityVersion(2).build())
            .payments(orderPayments)
            .build();

    when(repository.findById(any())).thenReturn(Optional.of(order));
    when(factory.create(anyString(), any())).thenReturn(orderPayment);
    when(service.addPaymentToOrder(any(), anyInt(),any())).thenReturn(order2);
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
    assertThrows(RuntimeException.class, () -> handler.execute(request));
  }

}
