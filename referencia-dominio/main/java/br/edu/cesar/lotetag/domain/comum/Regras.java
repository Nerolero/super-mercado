package br.edu.cesar.lotetag.domain.comum;

public final class Regras {
    private Regras() {
    }

    public static void exigir(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new RegraDeNegocioException(mensagem);
        }
    }

    public static boolean preenchido(String texto) {
        return texto != null && !texto.isBlank();
    }
}
