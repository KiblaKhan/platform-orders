package com.tgcs.ecp.orders.domain.validation;

import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.entities.OrderItem;

public interface OrderValidationService
{
  /**
   * This method will perform a pre-validation based on the OrderItem and the attribute defined in the request against the current status of the Order.
   *
   * @param order The Order against which the AddItemRequest operation is performed.
   * @param orderItem The OrderItem created from the AddItemRequest.
   * @throws com.tgcs.ecp.framework.common.exception.MissingInputException if validation fails
   */
  void validateAddOrderItemToOrder(Order order, OrderItem orderItem);

}
