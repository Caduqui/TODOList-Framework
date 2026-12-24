package org.example

/**
 * @author Guilherme Lima Conte
 */
class UrlMappings {
    static mappings = {
        "500"(view: '/error')
        "404"(view: '/notFound')
    }
}
