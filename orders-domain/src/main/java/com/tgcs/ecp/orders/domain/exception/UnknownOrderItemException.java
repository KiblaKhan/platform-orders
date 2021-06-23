package com.tgcs.ecp.orders.domain.exception;

import com.tgcs.ecp.framework.common.exception.EcpException;
import com.tgcs.ecp.framework.text.TextMessage;

public class UnknownOrderItemException extends EcpException
{
  public UnknownOrderItemException(TextMessage textMessage, Throwable cause)
  {
    super(textMessage, cause);
  }

  public UnknownOrderItemException(TextMessage textMessage)
  {
    this(textMessage, null);
  }
}
