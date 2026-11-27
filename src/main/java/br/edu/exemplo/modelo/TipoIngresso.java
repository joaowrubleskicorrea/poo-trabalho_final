package br.edu.exemplo.modelo;

public enum TipoIngresso {
    INTEIRA, MEIA_ENTRADA, VIP, PROMOCIONAL;

    public Ingresso criarIngresso(String id, String nome, String cpf, String justificativa) {
        switch (this) {
            case INTEIRA: return new Inteira(id, nome, cpf);
            case MEIA_ENTRADA: return new MeiaEntrada(id, nome, cpf, justificativa);
            case VIP: return new VIP(id, nome, cpf);
            default: return new Promocional(id, nome, cpf);
        }
    }
}
