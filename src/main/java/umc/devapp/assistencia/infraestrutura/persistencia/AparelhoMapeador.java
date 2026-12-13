package umc.devapp.assistencia.infraestrutura.persistencia;

import umc.devapp.assistencia.dominio.aparelho.Aparelho;
import umc.devapp.assistencia.dominio.aparelho.Imei;

final class AparelhoMapeador {

    private AparelhoMapeador() {
    }

    static AparelhoEntity paraEntity(Aparelho aparelho) {
        AparelhoEntity entity = new AparelhoEntity();
        entity.id = aparelho.getId();
        entity.sistemaOperacional = aparelho.getSistemaOperacional();
        entity.armazenamento = aparelho.getArmazenamento();
        entity.imei = aparelho.getImei().toString();
        entity.cor = aparelho.getCor();
        entity.numeroDeSerie = aparelho.getNumeroDeSerie();
        entity.defeitoRelatado = aparelho.getDefeitoRelatado();
        entity.estadoFisico = aparelho.getEstadoFisico();
        entity.acessoriosEntregues = aparelho.getAcessoriosEntregues();
        entity.dataEntrada = aparelho.getDataEntrada();
        entity.observacoes = aparelho.getObservacoes();
        return entity;
    }

    static Aparelho paraDominio(AparelhoEntity entity) {
        Aparelho aparelho = Aparelho.builder().sistemaOperacional(entity.sistemaOperacional)
                .armazenamento(entity.armazenamento).imei(new Imei(entity.imei)).cor(entity.cor)
                .numeroDeSerie(entity.numeroDeSerie).defeitoRelatado(entity.defeitoRelatado)
                .estadoFisico(entity.estadoFisico).acessorios(entity.acessoriosEntregues)
                .entregueEm(entity.dataEntrada).observacoes(entity.observacoes).constroi();
        aparelho.definirId(entity.id);
        return aparelho;
    }
}
