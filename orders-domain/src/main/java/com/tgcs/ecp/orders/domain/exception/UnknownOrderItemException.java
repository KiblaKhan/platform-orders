package com.tgcs.ecp.orders.domain.exception;

import com.tgcs.ecp.framework.common.exception.EcpException;
import com.tgcs.ecp.framework.text.TextMessage;
import com.tgcs.ecp.orders.text.OrdersText;

public class UnknownOrderItemException extends EcpException
{
  private static final TextMessage defaultErrorMessage = OrdersText.orderItemNotPresent();

  public UnknownOrderItemException(TextMessage textMessage, Throwable cause)
  {
    super(textMessage, cause);
  }

  public UnknownOrderItemException(TextMessage textMessage)
  {
    this(textMessage, (Throwable) null);
  }

  public UnknownOrderItemException(Throwable cause)
  {
    this(defaultErrorMessage, cause);
  }

  public UnknownOrderItemException()
  {
    this(defaultErrorMessage, (Throwable) null);
  }

}
