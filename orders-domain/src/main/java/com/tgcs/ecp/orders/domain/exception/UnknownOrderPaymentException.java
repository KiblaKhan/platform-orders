package com.tgcs.ecp.orders.domain.exception;

import com.tgcs.ecp.framework.common.exception.EcpException;
import com.tgcs.ecp.framework.text.TextMessage;

public class UnknownOrderPaymentException extends EcpException
{
  public UnknownOrderPaymentException(TextMessage textMessage, Throwable cause)
  {
    super(textMessage, cause);
  }

  public UnknownOrderPaymentException(TextMessage textMessage)
  {
    this(textMessage, null);
  }
}
