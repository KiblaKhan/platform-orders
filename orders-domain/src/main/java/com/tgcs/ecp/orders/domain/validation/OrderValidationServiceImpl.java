package com.tgcs.ecp.orders.domain.validation;

import com.tgcs.ecp.framework.common.exception.MissingInputException;
import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.valueobjects.OrderItemInputAttributes;
import com.tgcs.ecp.orders.text.OrdersText;

import java.util.Objects;

public class OrderValidationServiceImpl implements OrderValidationService
{
  @Override
  public void validateAddOrderItemToOrder(Order order, OrderItem orderItem)
  {
    Objects.requireNonNull(order);
    Objects.requireNonNull(orderItem);

    validatePriceRequired(orderItem);

  }

  /**
   * This utility method will validate if the provided OrderItem satisfies the PriceRequired rule.
   *
   * @param orderItem the OrderItem to run the check against.
   */
  private void validatePriceRequired(OrderItem orderItem)
  {
    if (orderItem.getItem().isPriceEntryRequired() && orderItem.getUnitPrice() == null)
    {
      throw new MissingInputException(OrdersText.orderAddItemPriceRequired(orderItem.getId()))
              .addMissingInput(OrderItemInputAttributes.InputAttributesKeys.UNIT_PRICE.getValue(), OrdersText.priceRequiredUserMessage());
    }
  }

}
