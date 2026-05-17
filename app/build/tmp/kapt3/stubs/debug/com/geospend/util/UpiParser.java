package com.geospend.util;

/**
 * Parses UPI payment notifications from Google Pay, PhonePe, Paytm, BHIM, etc.
 * Returns null if the notification is NOT a payment notification.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0010$\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0010\"\n\u0002\b\b\n\u0002\u0018\u0002\n\u0002\b\u0006\b\u00c6\u0002\u0018\u00002\u00020\u0001:\u0001\u001aB\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u0012\u0010\u000f\u001a\u0004\u0018\u00010\b2\u0006\u0010\u0010\u001a\u00020\bH\u0002J\u0010\u0010\u0011\u001a\u00020\b2\u0006\u0010\u0010\u001a\u00020\bH\u0002J\u0010\u0010\u0012\u001a\u00020\b2\u0006\u0010\u0013\u001a\u00020\bH\u0002J.\u0010\u0014\u001a\u0004\u0018\u00010\u00152\u0006\u0010\u0013\u001a\u00020\b2\b\u0010\u0016\u001a\u0004\u0018\u00010\b2\b\u0010\u0017\u001a\u0004\u0018\u00010\b2\b\u0010\u0018\u001a\u0004\u0018\u00010\bJ\f\u0010\u0019\u001a\u00020\b*\u00020\bH\u0002R\u0014\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001a\u0010\u0006\u001a\u000e\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\b0\u0007X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010\t\u001a\b\u0012\u0004\u0012\u00020\b0\u0004X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010\n\u001a\b\u0012\u0004\u0012\u00020\b0\u0004X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0017\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\b0\f\u00a2\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000e\u00a8\u0006\u001b"}, d2 = {"Lcom/geospend/util/UpiParser;", "", "()V", "AMOUNT_PATTERNS", "", "Lkotlin/text/Regex;", "APP_NAMES", "", "", "CREDIT_KEYWORDS", "PAYMENT_KEYWORDS", "UPI_PACKAGES", "", "getUPI_PACKAGES", "()Ljava/util/Set;", "extractAmount", "text", "extractMerchant", "inferAppName", "packageName", "parse", "Lcom/geospend/util/UpiParser$ParsedPayment;", "title", "body", "ticker", "capitalizeWords", "ParsedPayment", "app_debug"})
public final class UpiParser {
    @org.jetbrains.annotations.NotNull()
    private static final java.util.Set<java.lang.String> UPI_PACKAGES = null;
    @org.jetbrains.annotations.NotNull()
    private static final java.util.Map<java.lang.String, java.lang.String> APP_NAMES = null;
    @org.jetbrains.annotations.NotNull()
    private static final java.util.List<kotlin.text.Regex> AMOUNT_PATTERNS = null;
    @org.jetbrains.annotations.NotNull()
    private static final java.util.List<java.lang.String> PAYMENT_KEYWORDS = null;
    @org.jetbrains.annotations.NotNull()
    private static final java.util.List<java.lang.String> CREDIT_KEYWORDS = null;
    @org.jetbrains.annotations.NotNull()
    public static final com.geospend.util.UpiParser INSTANCE = null;
    
    private UpiParser() {
        super();
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.util.Set<java.lang.String> getUPI_PACKAGES() {
        return null;
    }
    
    /**
     * Try to parse a payment from notification title + body.
     * Returns null if this isn't a payment notification we should capture.
     */
    @org.jetbrains.annotations.Nullable()
    public final com.geospend.util.UpiParser.ParsedPayment parse(@org.jetbrains.annotations.NotNull()
    java.lang.String packageName, @org.jetbrains.annotations.Nullable()
    java.lang.String title, @org.jetbrains.annotations.Nullable()
    java.lang.String body, @org.jetbrains.annotations.Nullable()
    java.lang.String ticker) {
        return null;
    }
    
    private final java.lang.String extractAmount(java.lang.String text) {
        return null;
    }
    
    private final java.lang.String extractMerchant(java.lang.String text) {
        return null;
    }
    
    private final java.lang.String inferAppName(java.lang.String packageName) {
        return null;
    }
    
    private final java.lang.String capitalizeWords(java.lang.String $this$capitalizeWords) {
        return null;
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\f\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001B\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0006J\t\u0010\u000b\u001a\u00020\u0003H\u00c6\u0003J\t\u0010\f\u001a\u00020\u0003H\u00c6\u0003J\t\u0010\r\u001a\u00020\u0003H\u00c6\u0003J\'\u0010\u000e\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u0003H\u00c6\u0001J\u0013\u0010\u000f\u001a\u00020\u00102\b\u0010\u0011\u001a\u0004\u0018\u00010\u0001H\u00d6\u0003J\t\u0010\u0012\u001a\u00020\u0013H\u00d6\u0001J\t\u0010\u0014\u001a\u00020\u0003H\u00d6\u0001R\u0011\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\bR\u0011\u0010\u0004\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\t\u0010\bR\u0011\u0010\u0005\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\n\u0010\b\u00a8\u0006\u0015"}, d2 = {"Lcom/geospend/util/UpiParser$ParsedPayment;", "", "amount", "", "merchant", "sourceApp", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V", "getAmount", "()Ljava/lang/String;", "getMerchant", "getSourceApp", "component1", "component2", "component3", "copy", "equals", "", "other", "hashCode", "", "toString", "app_debug"})
    public static final class ParsedPayment {
        @org.jetbrains.annotations.NotNull()
        private final java.lang.String amount = null;
        @org.jetbrains.annotations.NotNull()
        private final java.lang.String merchant = null;
        @org.jetbrains.annotations.NotNull()
        private final java.lang.String sourceApp = null;
        
        public ParsedPayment(@org.jetbrains.annotations.NotNull()
        java.lang.String amount, @org.jetbrains.annotations.NotNull()
        java.lang.String merchant, @org.jetbrains.annotations.NotNull()
        java.lang.String sourceApp) {
            super();
        }
        
        @org.jetbrains.annotations.NotNull()
        public final java.lang.String getAmount() {
            return null;
        }
        
        @org.jetbrains.annotations.NotNull()
        public final java.lang.String getMerchant() {
            return null;
        }
        
        @org.jetbrains.annotations.NotNull()
        public final java.lang.String getSourceApp() {
            return null;
        }
        
        @org.jetbrains.annotations.NotNull()
        public final java.lang.String component1() {
            return null;
        }
        
        @org.jetbrains.annotations.NotNull()
        public final java.lang.String component2() {
            return null;
        }
        
        @org.jetbrains.annotations.NotNull()
        public final java.lang.String component3() {
            return null;
        }
        
        @org.jetbrains.annotations.NotNull()
        public final com.geospend.util.UpiParser.ParsedPayment copy(@org.jetbrains.annotations.NotNull()
        java.lang.String amount, @org.jetbrains.annotations.NotNull()
        java.lang.String merchant, @org.jetbrains.annotations.NotNull()
        java.lang.String sourceApp) {
            return null;
        }
        
        @java.lang.Override()
        public boolean equals(@org.jetbrains.annotations.Nullable()
        java.lang.Object other) {
            return false;
        }
        
        @java.lang.Override()
        public int hashCode() {
            return 0;
        }
        
        @java.lang.Override()
        @org.jetbrains.annotations.NotNull()
        public java.lang.String toString() {
            return null;
        }
    }
}