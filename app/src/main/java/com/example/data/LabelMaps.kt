package com.example.data

object LabelMaps {
    val regions = mapOf(
        "worldwide" to "Worldwide",
        "americas" to "Americas",
        "europe" to "Europe",
        "americas-europe" to "Americas & Europe",
        "asia-pacific" to "Asia Pacific",
        "other" to "Other"
    )

    val remotePolicies = mapOf(
        "fully-remote" to "Fully Remote",
        "remote-first" to "Remote First",
        "hybrid" to "Hybrid",
        "remote-friendly" to "Remote Friendly"
    )

    val companySizes = mapOf(
        "tiny" to "1-10 employees",
        "small" to "11-50 employees",
        "medium" to "51-200 employees",
        "large" to "201-1000 employees",
        "enterprise" to "1000+ employees"
    )

    val technologies = mapOf(
        "javascript" to "JavaScript",
        "typescript" to "TypeScript",
        "react" to "React",
        "nodejs" to "Node.js",
        "python" to "Python",
        "ruby" to "Ruby",
        "go" to "Go",
        "java" to "Java",
        "php" to "PHP",
        "rust" to "Rust",
        "dotnet" to ".NET",
        "elixir" to "Elixir",
        "scala" to "Scala",
        "swift" to "Swift",
        "cloud" to "Cloud",
        "devops" to "DevOps",
        "docker" to "Docker",
        "kubernetes" to "Kubernetes",
        "infrastructure" to "Infrastructure",
        "linux" to "Linux",
        "mobile" to "Mobile Development",
        "data" to "Data",
        "ml" to "ML/AI",
        "sql" to "SQL",
        "postgres" to "PostgreSQL",
        "nosql" to "NoSQL",
        "search" to "Search",
        "graphql" to "GraphQL",
        "api" to "API"
    )

    val featuredCompanySlugs = listOf(
        "automattic",
        "stripe",
        "netlify",
        "github",
        "linear",
        "zapier",
        "buffer",
        "vercel"
    )

    fun regionLabel(key: String): String = regions[key] ?: key.replaceFirstChar { it.uppercase() }
    fun policyLabel(key: String): String = remotePolicies[key] ?: key.replaceFirstChar { it.uppercase() }
    fun sizeLabel(key: String): String = companySizes[key] ?: key.replaceFirstChar { it.uppercase() }
    fun techLabel(key: String): String = technologies[key] ?: key.replaceFirstChar { it.uppercase() }

    /**
     * Decodes remote-1 leadership proximity codes (e.g., C*, V*, Mdo, Dtz)
     */
    fun decodeProximity(code: String): String {
        if (code.isBlank()) return ""
        val role = when {
            code.startsWith("VP") -> "VPs"
            code.startsWith("C") -> "C-Suite"
            code.startsWith("V") -> "VPs"
            code.startsWith("D") -> "Directors"
            code.startsWith("M") -> "Managers"
            else -> "Leaders"
        }
        val scope = when {
            code.contains("*") -> "anywhere with internet"
            code.contains("mh") -> "medium-haul flight range"
            code.contains("na") -> "North America"
            code.contains("tz") -> "specific time zone(s)"
            code.contains("dd") -> "driving distance of office"
            code.contains("ma") -> "same metro area as office"
            code.contains("do") -> "domestic (office country)"
            else -> "remote-capable"
        }
        return "$role remote: $scope"
    }
}
