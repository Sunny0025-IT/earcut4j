// Function to get version from Git tag - only called when publishing
fun getVersionFromGitTag(): String {
    val process = ProcessBuilder("git", "describe", "--tags", "--exact-match", "HEAD")
        .redirectOutput(ProcessBuilder.Redirect.PIPE)
        .redirectError(ProcessBuilder.Redirect.PIPE)
        .start()
    
    val output = process.inputStream.bufferedReader().readText().trim()
    val exitCode = process.waitFor()
    
    if (exitCode == 0 && output.isNotEmpty()) {
        if (output.matches(Regex("\\d+\\.\\d+\\.\\d+"))) {
            return output
        } else {
            throw GradleException("Git tag '$output' does not follow semantic versioning format (num.num.num)")
        }
    } else {
        // Fallback to 1.0.0 if no git tag found
        return "1.0.0"
    }
}

// Export the function to the project
extra["getVersionFromGitTag"] = ::getVersionFromGitTag
