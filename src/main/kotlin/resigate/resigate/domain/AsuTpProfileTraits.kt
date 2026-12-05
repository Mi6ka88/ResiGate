package resigate.resigate.domain

/**
 * Признаки, которые имеют смысл только с контекстом организации и АСУ ТП:
 * списки вендоров, порталов удалённого доступа, доменов организации. Данные для проверки берутся из БД.
 *
 * Роль получателя и отраслевая терминология сюда не входят: это не признаки фишинга,
 * а модификаторы риска, см. [RiskModifier].
 */
sealed class AsuTpProfileTraits (val url:String, val domain:String ) {

    /**
     * Страница выдаёт себя за вендора оборудования или ПО АСУ ТП (название, логотип, title),
     * но её домен не входит в доверенные домены этого вендора.
     * В отличие от [UrlTraits.LookalikeDomain] проверяется содержимое страницы, а не строка домена.
     */
    class ImpersonatesVendor(
        url: String,
        domain: String,
        /** Название вендора, которого имитируют. */
        val vendor: String
    ) : AsuTpProfileTraits(url, domain)

    /**
     * Страница от имени вендора предлагает скачать прошивку, обновление или дистрибутив ПО,
     * а домен не входит в доверенные. Сценарий подмены ПО вендора (кампания Dragonfly/Havex).
     */
    class FakeVendorSoftwareDownload(
        url: String,
        domain: String,
        /** Название вендора, от имени которого предлагается файл. */
        val vendor: String,
        /** Имя предлагаемого файла. */
        val fileName: String
    ) : AsuTpProfileTraits(url, domain)

    /**
     * Страница копирует портал удалённого доступа, который используется в организации
     * (VPN, RDP-шлюз, TeamViewer, AnyDesk), но открыта не на его адресе.
     * Удалённый доступ — основной путь злоумышленника в технологическую сеть.
     */
    class RemoteAccessPortalImpersonation(
        url: String,
        domain: String,
        /** Продукт или портал, который имитируется (из справочника порталов организации). */
        val product: String
    ) : AsuTpProfileTraits(url, domain)

    /**
     * Домен похож на собственный домен организации (corp-portal.ru вместо corpportal.ru).
     * В отличие от [UrlTraits.LookalikeDomain], где сравнение идёт с общим списком известных брендов,
     * здесь используется список доменов самой организации из её профиля.
     */
    class OrganizationDomainLookalike(
        url: String,
        domain: String,
        /** Домен организации, на который похож проверяемый. */
        val organizationDomain: String,
        /** Расстояние редактирования между доменами. */
        val distance: Int
    ) : AsuTpProfileTraits(url, domain)

    /**
     * Приманка на тему закупок и тендеров («коммерческое предложение», «тендерная документация»,
     * «счёт на оплату поставки»). Типичный сюжет рассылок против промышленных предприятий.
     */
    class ProcurementLure(
        url: String,
        domain: String,
        /** Найденные фразы. */
        val phrases: List<String>
    ) : AsuTpProfileTraits(url, domain)
}
