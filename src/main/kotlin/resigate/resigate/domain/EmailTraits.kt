package resigate.resigate.domain

/**
 * Признаки самого письма (заголовки, отправитель). Создаются только при проверке через почтовый шлюз.
 * Ссылки из письма проверяются отдельно через [UrlTraits], [ContentTraits] и [AsuTpProfileTraits].
 */
sealed class EmailTraits (val sender: String, val senderDomain: String) {

    /**
     * Письмо подаётся как внутреннее (отображаемое имя совпадает с сотрудником или подразделением,
     * например «IT-отдел»), но домен отправителя внешний.
     */
    class ExternalSenderClaimsInternalOrigin(
        sender: String,
        senderDomain: String,
        /** Отображаемое имя из заголовка From. */
        val displayName: String,
        /** Сотрудник или подразделение из справочника организации, за которое выдаёт себя отправитель. */
        val claimedIdentity: String
    ) : EmailTraits(sender, senderDomain)

    /** Не пройдены проверки подлинности отправителя: SPF, DKIM или DMARC. */
    class SenderAuthenticationFailed(
        sender: String,
        senderDomain: String,
        /** Какие проверки не пройдены, например ["SPF", "DMARC"]. */
        val failedChecks: List<String>
    ) : EmailTraits(sender, senderDomain)

    /** Ответ уйдёт не отправителю: домен в Reply-To отличается от домена в From. */
    class ReplyToMismatch(
        sender: String,
        senderDomain: String,
        /** Домен из заголовка Reply-To. */
        val replyToDomain: String
    ) : EmailTraits(sender, senderDomain)
}
