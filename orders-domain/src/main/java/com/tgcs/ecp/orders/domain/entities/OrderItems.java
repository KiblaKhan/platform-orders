package com.tgcs.ecp.orders.domain.entities;

import com.tgcs.ecp.domain.common.valueobjects.CurrencyAmount;
import com.tgcs.ecp.framework.common.exception.EcpException;
import com.tgcs.ecp.orders.domain.exception.UnknownOrderItemException;
import com.tgcs.ecp.orders.domain.ids.OrderItemId;
import com.tgcs.ecp.orders.text.OrdersText;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Currency;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

public class OrderItems
{
  private List<OrderItem> itemList;
  private Currency currency;

  public OrderItems(Currency currency)
  {
    this.currency = currency;
    this.itemList = new ArrayList<>();
  }

  public List<OrderItem> getItems()
  {
    return Collections.unmodifiableList(itemList);
  }

  public List<OrderItem> getActiveItems()
  {
    return Collections.unmodifiableList(
            itemList.stream()
            .filter(i -> !i.isVoided())
            .collect(Collectors.toList()));
  }

  public int getItemsCount()
  {
    // TODO: in the future take into account the UnitOfMeasure of the item.
    return itemList.stream()
            .map(OrderItem::getQuantity)
            .map(BigDecimal::intValue)
            .reduce(0, Integer::sum);
  }

  public int getActiveItemsCount()
  {
    // TODO: in the future take into account the UnitOfMeasure of the item.
    return itemList.stream()
            .filter(i -> !i.isVoided())
            .filter(i -> !i.getItem().isDepositItem())
            .map(OrderItem::getQuantity)
            .map(BigDecimal::intValue)
            .reduce(0, Integer::sum);
  }

  public Optional<OrderItem> getItemById(OrderItemId orderItemId)
  {
    Objects.requireNonNull(orderItemId);

    return itemList.stream()
            .filter(i -> i.getId().equals(orderItemId))
            .findAny();
  }

  public List<OrderItem> getChildItems(OrderItemId parentItemId)
  {
    Objects.requireNonNull(parentItemId);

    List<OrderItem> linkedItems = new ArrayList<>();

    itemList.stream()
            .filter(i -> i.getParentOrderItemId() != null && i.getParentOrderItemId().equals(parentItemId))
            .forEach(i -> {
              linkedItems.add(i);
              linkedItems.addAll(getChildItems(i.getId()));
            });

    return linkedItems;
  }

  public void addOrderItem(OrderItem orderItem)
  {
    itemList.add(Objects.requireNonNull(orderItem));
  }

  public boolean containsOrderItem(OrderItemId orderItemId)
  {
    return itemList.stream()
            .anyMatch(i -> i.getId().equals(Objects.requireNonNull(orderItemId)));
  }

  public CurrencyAmount getAmount()
  {
    return getActiveItems().stream()
            .map(OrderItem::getAmount)
            .reduce(new CurrencyAmount(currency, BigDecimal.ZERO), CurrencyAmount::add);
  }

  public CurrencyAmount getAmountWithoutTax()
  {
    return getActiveItems().stream()
            .map(OrderItem::getAmountWithoutTax)
            .reduce(new CurrencyAmount(currency, BigDecimal.ZERO), CurrencyAmount::add);
  }

  public void voidOrderItem(OrderItemId orderItemId)
  {
    Objects.requireNonNull(orderItemId);

    getItemById(orderItemId)
            .ifPresentOrElse(this::voidOrderItem, () -> {
              throw new UnknownOrderItemException(OrdersText.orderVoidItemNotPresent());
            });
  }

  private void voidOrderItem(OrderItem orderItem)
  {
    if (orderItem.isChildItem())
    {
      throw new EcpException(OrdersText.orderVoidItemNotAllowed());
    }
    orderItem.voidItem();
    getChildItems(orderItem.getId()).forEach(OrderItem::voidItem);
  }

  public void changeItemQuantity(OrderItemId orderItemId, BigDecimal quantity)
  {
    Objects.requireNonNull(orderItemId);
    Objects.requireNonNull(quantity);

    getItemById(orderItemId)
            .ifPresentOrElse(i -> changeItemQuantity(i, quantity), () -> {
              throw new UnknownOrderItemException(OrdersText.orderChangeItemQuantityItemNotPresent());
            });
  }

  private void changeItemQuantity(OrderItem orderItem, BigDecimal quantity)
  {
    if (orderItem.isChildItem())
    {
      throw new EcpException(OrdersText.orderChangeItemQuantityNotAllowed());
    }
    orderItem.setQuantity(quantity);
    getChildItems(orderItem.getId()).forEach(item -> item.setQuantity(quantity));
  }
}
