-keepattributes Signature,InnerClasses,EnclosingMethod,RuntimeVisibleAnnotations,AnnotationDefault
-keepattributes SourceFile,LineNumberTable
# The error's type is all a log line of an installed app says about it, and typed failure names stay
# useful before Crashlytics has processed the matching mapping.
-keepnames class * extends java.lang.Throwable
