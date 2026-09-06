package com.agricolacertini.application.model.domain;

public enum StatoOrdine {
    VENDUTO("Vendita di prodotti, che comporta la consegna di beni al cliente e il pagamento da parte del cliente."),
    CONFERMATO("Accettazione formale dell'ordine di un acquisto, che sancisce l'accordo tra venditore e cliente su acquisto, prezzi e prodotti."),
    ANNULLATO("Stato di un ordine che è stato cancellato o annullato, indicando che non sarà più elaborato o consegnato.");

    private final String description;

    StatoOrdine(String s) {
        this.description = s;
    }
}
