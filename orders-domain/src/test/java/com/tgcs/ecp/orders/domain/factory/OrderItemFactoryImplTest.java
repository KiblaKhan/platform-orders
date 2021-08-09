package com.tgcs.ecp.orders.domain.factory;

import com.tgcs.ecp.domain.common.valueobjects.CurrencyAmount;
import com.tgcs.ecp.framework.common.StringIdGenerator;
import com.tgcs.ecp.items.domain.aggregate.CatalogItem;
import com.tgcs.ecp.orders.domain.api.ItemService;
import com.tgcs.ecp.orders.domain.api.TenderService;
import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.ids.OrderItemId;
import com.tgcs.ecp.orders.domain.valueobjects.EntryMethodEnum;
import com.tgcs.ecp.orders.domain.valueobjects.OrderItemInputAttributes;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.HashMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@EnableAutoConfiguration
@ExtendWith(SpringExtension.class)
public class OrderItemFactoryImplTest
{
  private final Currency currencyEUR = Currency.getInstance("EUR");

  @MockBean
  private ItemService itemService;

  @MockBean
  private StringIdGenerator stringIdGenerator;

  @MockBean
  private TenderService tenderService;

  @Autowired
  private OrderItemFactoryImpl orderItemFactory;

  @Test
  public void createOrderItemTest()
  {
    OrderItemId orderItemId = new OrderItemId("123");
    String itemId = "1";
    BigDecimal quantity = BigDecimal.ONE;
    CurrencyAmount amount = new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.ONE);
    OrderItemInputAttributes inputAttributes = new OrderItemInputAttributes(new HashMap<>());

    CatalogItem catalogItem = CatalogItem.newBuilder()
            .catalogItemId(itemId)
            .unitPrice(amount)
            .build();

    when(stringIdGenerator.generateId()).thenReturn("123");

    OrderItem orderItem = orderItemFactory.create(catalogItem, quantity, "", EntryMethodEnum.MANUAL, currencyEUR, inputAttributes);
    assertNotNull(orderItem);
    assertEquals(orderItemId, orderItem.getId());
    assertEquals(itemId, orderItem.getItem().getId().getValue());
    assertEquals("EUR", orderItem.getUnitPrice().getCurrency().getCurrencyCode());
    assertEquals(new BigDecimal(1), orderItem.getUnitPrice().getAmount());
  }

  @Test
  public void createOrderItemWithEntryMethodManualTest()
  {
    OrderItemId orderItemId = new OrderItemId("123");
    String itemId = "1";
    BigDecimal quantity = BigDecimal.ONE;
    CurrencyAmount amount = new CurrencyAmount(currencyEUR, BigDecimal.ONE);
    OrderItemInputAttributes inputAttributes = new OrderItemInputAttributes(new HashMap<>());

    CatalogItem catalogItem = CatalogItem.newBuilder()
            .catalogItemId(itemId)
            .unitPrice(amount)
            .build();

    when(stringIdGenerator.generateId()).thenReturn("123");

    OrderItem orderItem = orderItemFactory.create(catalogItem, quantity, itemId, EntryMethodEnum.MANUAL, currencyEUR,
            inputAttributes);
    assertNotNull(orderItem);
    assertEquals(orderItemId, orderItem.getId());
    assertEquals(itemId, orderItem.getItem().getId().getValue());
    assertEquals("EUR", orderItem.getUnitPrice().getCurrency().getCurrencyCode());
    assertEquals(new BigDecimal(1), orderItem.getUnitPrice().getAmount());
    assertEquals(BigDecimal.ONE, orderItem.getQuantity());
    assertEquals(itemId, orderItem.getEntryData());
    assertEquals(EntryMethodEnum.MANUAL, orderItem.getEntryMethod());
  }

  @Test
  public void createOrderItemWithEntryMethodNullTest()
  {
    String itemId = "1";
    BigDecimal quantity = BigDecimal.ONE;
    CurrencyAmount amount = new CurrencyAmount(currencyEUR, BigDecimal.ONE);
    OrderItemInputAttributes inputAttributes = new OrderItemInputAttributes(new HashMap<>());

    CatalogItem catalogItem = CatalogItem.newBuilder()
            .catalogItemId(itemId)
            .unitPrice(amount)
            .build();

    when(stringIdGenerator.generateId()).thenReturn("123");

    assertThrows(NullPointerException.class, () -> orderItemFactory.create(catalogItem, quantity, itemId, null,
            currencyEUR, inputAttributes));
  }

  @Test
  public void createOrderItemNegativePriceTest()
  {
    String itemId = "1";
    BigDecimal quantity = BigDecimal.ONE;
    CurrencyAmount amount = new CurrencyAmount(currencyEUR, BigDecimal.valueOf(2));
    OrderItemInputAttributes inputAttributes = new OrderItemInputAttributes(new HashMap<>());

    CatalogItem catalogItem = CatalogItem.newBuilder()
            .catalogItemId(itemId)
            .unitPrice(amount)
            .negativePrice(true)
            .build();

    when(stringIdGenerator.generateId()).thenReturn("123");

    var orderItem = orderItemFactory.create(catalogItem, quantity, "", EntryMethodEnum.MANUAL, currencyEUR, inputAttributes);

    assertThat(orderItem.getUnitPrice().getAmount()).isEqualTo(BigDecimal.valueOf(2).negate());
  }
}
