import java.util.List;

public final class RuleFactory {

    private RuleFactory() { }

    public static List<AnalysisRule> create() {
        return List.of(
                new HardcodedCredentialsRule(),
                new SQLInjectionConcatRule(),
                new InsecureDeserializationPickleRule(),
                new InsecureYamlLoadRule(),
                new InsecureCookieConfigRule(),
                new WeakHashAlgorithmRule(),
                new InsecureRandomForSecretsRule(),
                new WeakCryptographyModeRule(),
                new HardcodedCryptoKeyRule(),
                new InsecurePasswordHashingRule(),
                new JWTWeakConfigurationRule(),
                new TLSVerificationDisabledRule(),
                new InsecureHttpUsageRule(),
                new RequestsWithoutTimeoutRule(),
                new BasicAuthOverHttpRule(),
                new OpenRedirectRule(),
                new PathTraversalRule(),
                new FileOverwriteRiskRule(),
                new InsecureTempFileUsageRule(),
                new UnsafeArchiveExtractionRule(),
                new UnsafeFilePermissionsRule(),
                new DangerousFileDeleteRule(),
                new DeepNestingRule(),
                new CyclomaticComplexityRule(),
                new LongMethodRule(),
                new MagicNumbersRule(),
                new TodoCommentsRule(),
                new CodeDuplicationRule(),
                new LongParameterListRule(),
                new GlobalVariableRule(),
                new UnusedImportsRule(),
                new DeadCodeRule()
        );
    }
}