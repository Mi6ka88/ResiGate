package resigate.resigate.domain

/**
 * Признаки, найденные на самой странице. Не зависят от организации.
 * Создаётся только для сработавших признаков, остальные в список не попадают.
 *
 * Ограничение: для проверки страницу нужно загрузить (изолированный краулер / headless-браузер).
 * Против AiTM-прокси (Evilginx и т.п.), которые отдают настоящую страницу, и против cloaking
 * (форма скрывается от сканеров) эти признаки не работают, остаются только [UrlTraits].
 */
sealed class ContentTraits (val url:String, val domain:String ) {

    /** На странице есть поле ввода пароля (input type=password). Сам по себе слабый признак, усиливается в сочетании с другими. */
    class PasswordFormPresent(
        url: String,
        domain: String
    ) : ContentTraits(url, domain)

    /**
     * Форма отправляет данные на другой домен, не на тот, где открыта страница.
     * Признак средней силы: большинство фишинговых наборов отправляют форму на свой же хост,
     * а легитимный вход через SSO (ADFS, Keycloak, Госуслуги) тоже уходит на чужой домен.
     * Поэтому домены доверенных SSO-провайдеров из настроек политик исключаются.
     */
    class FormActionToForeignDomain(
        url: String,
        domain: String,
        /** Домен из атрибута action формы, куда уйдут данные. */
        val actionDomain: String
    ) : ContentTraits(url, domain)

    /**
     * Данные формы уходят в известный канал утечки: Telegram Bot API, Discord webhook,
     * сервисы приёма форм. Легитимные страницы входа так не делают, поэтому признак сильный.
     * Проверяется и атрибут action, и адреса в скриптах страницы (отправка через fetch/XHR).
     */
    class CredentialExfiltrationEndpoint(
        url: String,
        domain: String,
        /** Адрес, куда отправляются данные. */
        val endpoint: String,
        /** Тип канала: telegram, discord, form-service и т.п. */
        val channel: String
    ) : ContentTraits(url, domain)

    /**
     * Страница запрашивает одноразовый код (OTP, код из SMS, код из приложения-аутентификатора).
     * Характерно для фишинга VPN и удалённого доступа: злоумышленнику нужен второй фактор, чтобы сразу войти.
     */
    class OtpCodeRequested(
        url: String,
        domain: String
    ) : ContentTraits(url, domain)

    /**
     * Страница предлагает скачать исполняемый файл или архив
     * («обновление VPN-клиента», «новый сертификат», «документ»).
     */
    class SuspiciousFileDownload(
        url: String,
        domain: String,
        /** Имя скачиваемого файла. */
        val fileName: String,
        /** Расширение: exe, msi, lnk, hta, iso, zip и т.п. Список опасных расширений берётся из настроек политик. */
        val extension: String
    ) : ContentTraits(url, domain)

    /**
     * В тексте есть давление срочностью («аккаунт будет заблокирован», «действуйте немедленно»).
     * На странице признак слабый, основное его место в тексте письма (тот же словарь используется почтовым шлюзом).
     */
    class UrgencyPhrases(
        url: String,
        domain: String,
        /** Найденные фразы, их удобно показывать в объяснении вердикта. */
        val phrases: List<String>
    ) : ContentTraits(url, domain)

    /**
     * Страница почти целиком состоит из фрейма, загруженного с другого домена.
     * Так фишинговую форму показывают с «чистого» адреса, чтобы скрыть её настоящий хост.
     */
    class FullPageForeignFrame(
        url: String,
        domain: String,
        /** Адрес, который загружается во фрейме. */
        val src: String
    ) : ContentTraits(url, domain)

    /**
     * Содержимое страницы скрыто и собирается скриптом: длинная base64-строка декодируется
     * (atob, unescape) и вставляется в DOM (document.write, innerHTML). Так фишинговые наборы обходят сканеры.
     * Обычная минификация бандлов признаком не считается.
     */
    class ObfuscatedScript(
        url: String,
        domain: String
    ) : ContentTraits(url, domain)

    /**
     * Логотипы, стили или скрипты загружаются с домена того бренда, под который маскируется страница,
     * а сама страница лежит на другом домене. Прямой след клонирования чужой страницы.
     */
    class ResourcesFromImpersonatedDomain(
        url: String,
        domain: String,
        /** Домен, с которого подгружаются ресурсы (домен оригинала). */
        val sourceDomain: String,
        /** Сколько ресурсов загружается с этого домена. */
        val resourceCount: Int
    ) : ContentTraits(url, domain)
}
