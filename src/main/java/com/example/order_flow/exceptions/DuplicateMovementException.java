package com.example.order_flow.exceptions;

import com.example.order_flow.entity.enums.MovementReason;
import org.springframework.dao.DuplicateKeyException;

public class DuplicateMovementException extends RuntimeException {
    public DuplicateMovementException(Integer orderId, Integer productId,
                                      MovementReason reason, DuplicateKeyException e)
    {
        super("Duplicate operation | order : '" + orderId + "' , product : '" +
                productId + "', for reason : " +reason.toString(), e);
    }
}
