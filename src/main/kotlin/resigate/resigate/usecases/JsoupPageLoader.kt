package resigate.resigate.usecases

import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component

private const val BYTES_IN_KB = 1024

@Component
class JsoupPageLoader(
    @Value("\${jSoup.userAgent}")
    private val userAgent: String,
    @Value("\${jSoup.timeout}")
    private val timeout: Int
) : HtmlFetcher {
    override fun fetchHtml(url: String, maxBodySizeKb: Int): Document {
        return Jsoup
            .connect(url)
            .timeout(timeout)
            .followRedirects(true)
            .maxBodySize(maxBodySizeKb * BYTES_IN_KB)
            .userAgent(userAgent)
            .get()
    }
}

interface HtmlFetcher {
    fun fetchHtml(url: String, maxBodySizeKb: Int): Document
}
