package com.tgcs.ecp.orders.domain.entities;

import com.tgcs.ecp.domain.common.valueobjects.CurrencyAmount;
import com.tgcs.ecp.orders.domain.exception.UnknownOrderItemException;
import com.tgcs.ecp.framework.common.exception.EcpException;
import com.tgcs.ecp.orders.domain.ids.OrderItemId;
import com.tgcs.ecp.orders.text.OrdersText;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class OrderItems
{
  private List<OrderItem> itemList;

  public OrderItems()
  {
    this.itemList = new ArrayList<>();
  }

  public List<OrderItem> getItems()
  {
    return Collections.unmodifiableList(itemList);
  }

  public List<OrderItem> getActiveItems()
  {
    return itemList.stream()
            .filter(i -> !i.isVoided())
            .collect(Collectors.toUnmodifiableList());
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
            .map(OrderItem::getQuantity)
            .map(BigDecimal::intValue)
            .reduce(0, Integer::sum);
  }

  public OrderItem getItemById(OrderItemId orderItemId)
  {
    return itemList.stream()
            .filter(i -> i.getId().equals(Objects.requireNonNull(orderItemId)))
            .findAny()
            .orElse(null);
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

  public BigDecimal getAmount()
  {
    return getActiveItems().stream()
            .map(OrderItem::getAmount)
            .map(CurrencyAmount::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
  }

  public BigDecimal getAmountWithoutTax()
  {
    return getActiveItems().stream()
            .map(OrderItem::getAmountWithoutTax)
            .map(CurrencyAmount::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
  }

  public void voidOrderItem(OrderItemId orderItemId)
  {
    Objects.requireNonNull(orderItemId);

    if (!this.containsOrderItem(orderItemId))
    {
      throw new UnknownOrderItemException(OrdersText.orderVoidItemNotPresent());
    }

    itemList.stream()
            .filter(i -> i.getId().equals(orderItemId))
            .findFirst()
            .ifPresent(OrderItem::voidItem);
  }

  public void changeItemQuantity(OrderItemId orderItemId, BigDecimal quantity)
  {
    var originalOrderItem = getItemById(orderItemId);

    if (originalOrderItem == null)
    {
      throw new EcpException(OrdersText.orderChangeItemQuantityItemNotPresent(orderItemId.toString()));
    }

    if (!originalOrderItem.getItem().isQuantityChangeAllowed())
    {
      throw new EcpException(OrdersText.orderChangeItemQuantityNotAllowed(orderItemId));
    }

    var updatedItem = OrderItem.newBuilder()
            .orderItemId(orderItemId.toString())
            .unitPrice(originalOrderItem.getUnitPrice())
            .catalogItem(originalOrderItem.getItem())
            .taxes(originalOrderItem.getTaxes())
            .voided(originalOrderItem.isVoided())
            .attributes(originalOrderItem.getAttributes())
            .quantity(quantity)
            .build();

    itemList.stream()
            .filter(i -> i.getId().equals(Objects.requireNonNull(orderItemId)))
            .findFirst()
            .map(i -> itemList.remove(i));

    itemList.add(updatedItem);
  }

}
