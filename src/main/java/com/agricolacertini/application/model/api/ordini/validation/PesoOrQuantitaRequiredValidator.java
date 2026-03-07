package com.agricolacertini.application.model.api.ordini.validation;

import com.agricolacertini.application.model.api.ordini.DettaglioOrdineRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PesoOrQuantitaRequiredValidator
        implements ConstraintValidator<PesoOrQuantitaRequired, DettaglioOrdineRequest> {

    @Override
    public boolean isValid(DettaglioOrdineRequest value, ConstraintValidatorContext context) {
        if (value == null) {
            return true; // sarà @NotNull altrove se necessario
        }

        Integer qta = value.getQuantita();
        Double peso = value.getPeso();

        boolean hasQta = qta != null && qta > 0;
        boolean hasPeso = peso != null && peso.compareTo(0.0) > 0;

        if (hasQta || hasPeso) {
            return true;
        }

        // messaggio su proprietà "quantita"
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(
                "Deve essere valorizzato almeno uno tra peso e quantita"
        ).addPropertyNode("quantita").addConstraintViolation();

        return false;
    }
}

