# HubBook provider crash investigation

## Reported class

```smali
.class public final LX/0ARY;
.super Ljava/lang/Object;
.source ""

# interfaces
.implements Ljava/lang/Runnable;


# static fields
.field public static final __redex_internal_original_name:Ljava/lang/String; = "MuteStatusCleanUpAppJob$cleanUpMuteStatusRows$1"


# instance fields
.field public final synthetic A00:Lcom/facebook/messaging/push/dedup/appjob/cleanup/MuteStatusCleanUpAppJob;


# direct methods
.method public constructor <init>(Lcom/facebook/messaging/push/dedup/appjob/cleanup/MuteStatusCleanUpAppJob;)V
    .locals 0

    iput-object p1, p0, LX/0ARY;->A00:Lcom/facebook/messaging/push/dedup/appjob/cleanup/MuteStatusCleanUpAppJob;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 8

    iget-object v7, p0, LX/0ARY;->A00:Lcom/facebook/messaging/push/dedup/appjob/cleanup/MuteStatusCleanUpAppJob;

    iget-object v1, v7, Lcom/facebook/messaging/push/dedup/appjob/cleanup/MuteStatusCleanUpAppJob;->A00:Landroid/content/Context;

    invoke-virtual {v1}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    sget-object v6, LX/085T;->A03:Landroid/net/Uri;

    const-string/jumbo v5, "queryCleanUpMuteStatus failed"

    const-string v4, "MuteStatusCleanUpAppJob"

    const/16 v0, 0x1c5

    invoke-static {v0}, LX/04sD;->A00(I)Ljava/lang/String;

    move-result-object v3

    const/4 v2, 0x0

    :try_start_0
    iget-boolean v0, v7, Lcom/facebook/messaging/push/dedup/appjob/cleanup/MuteStatusCleanUpAppJob;->A04:Z

    if-eqz v0, :cond_1

    invoke-virtual {v1}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;

    move-result-object v1

    const v0, 0xdf9edda

    invoke-static {v1, v6, v0}, LX/00C7;->A00(Landroid/content/ContentResolver;Landroid/net/Uri;I)Landroid/content/ContentProviderClient;

    move-result-object v1

    if-eqz v1, :cond_0
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_3
    .catch Landroid/os/DeadObjectException; {:try_start_0 .. :try_end_0} :catch_2
    .catch Landroid/database/sqlite/SQLiteException; {:try_start_0 .. :try_end_0} :catch_1
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    :try_start_1
    invoke-virtual {v1, v6, v2, v2}, Landroid/content/ContentProviderClient;->delete(Landroid/net/Uri;Ljava/lang/String;[Ljava/lang/String;)I

    goto :goto_3
    :try_end_1
    .catch Ljava/lang/IllegalArgumentException; {:try_start_1 .. :try_end_1} :catch_0
    .catch Landroid/os/DeadObjectException; {:try_start_1 .. :try_end_1} :catch_0
    .catch Landroid/database/sqlite/SQLiteException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    :catch_0
    move-exception v0

    move-object v2, v1

    goto :goto_0

    :cond_0
    :try_start_2
    invoke-static {v6, v3}, LX/01Bz;->A0S(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/IllegalArgumentException;

    move-result-object v0

    throw v0

    :cond_1
    invoke-virtual {v1}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;

    move-result-object v0

    invoke-virtual {v0, v6, v2, v2}, Landroid/content/ContentResolver;->delete(Landroid/net/Uri;Ljava/lang/String;[Ljava/lang/String;)I

    return-void
    :try_end_2
    .catch Ljava/lang/IllegalArgumentException; {:try_start_2 .. :try_end_2} :catch_3
    .catch Landroid/os/DeadObjectException; {:try_start_2 .. :try_end_2} :catch_2
    .catch Landroid/database/sqlite/SQLiteException; {:try_start_2 .. :try_end_2} :catch_1
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    :catch_1
    move-exception v0

    goto :goto_0

    :catch_2
    move-exception v0

    goto :goto_0

    :catch_3
    move-exception v0

    :goto_0
    :try_start_3
    invoke-static {v4, v0, v5}, LX/00oX;->A0N(Ljava/lang/String;Ljava/lang/Throwable;Ljava/lang/String;)V

    goto :goto_2
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    :catchall_0
    move-exception v0

    if-eqz v2, :cond_2

    goto :goto_1

    :catchall_1
    move-exception v0

    move-object v2, v1

    :goto_1
    invoke-static {v2}, LX/05hP;->A00(Ljava/lang/Object;)V

    :cond_2
    throw v0

    :goto_2
    if-eqz v2, :cond_3

    invoke-static {v2}, LX/05hP;->A00(Ljava/lang/Object;)V

    return-void

    :goto_3
    invoke-static {v1}, LX/05hP;->A00(Ljava/lang/Object;)V

    :cond_3
    return-void
.end method

```

## Provider references

## smali*/X/085T.smali

```smali
.class public abstract LX/085T;
.super Ljava/lang/Object;
.source ""


# static fields
.field public static final A00:Landroid/net/Uri;

.field public static final A01:Landroid/net/Uri;

.field public static final A02:Landroid/net/Uri;

.field public static final A03:Landroid/net/Uri;

.field public static final A04:Landroid/net/Uri;

.field public static final A05:Landroid/net/Uri;

.field public static final A06:Landroid/net/Uri;


# direct methods
.method public static constructor <clinit>()V
    .locals 2

    const-string v1, "content://com.facebook.katana.ClientMessagePushDedupInfoProvider/mutestatus"

    sget-boolean v0, LX/008I;->A02:Z

    invoke-static {v1}, LX/07eH;->A0A(Ljava/lang/String;)Landroid/net/Uri;

    move-result-object v0

    sput-object v0, LX/085T;->A03:Landroid/net/Uri;

    const-string v0, "content://com.facebook.wakizashi.ClientMessagePushDedupInfoProvider/mutestatus"

    invoke-static {v0}, LX/07eH;->A0A(Ljava/lang/String;)Landroid/net/Uri;

    move-result-object v0

    sput-object v0, LX/085T;->A01:Landroid/net/Uri;

    const-string v0, "content://com.facebook.orca.ClientMessagePushDedupInfoProvider/mutestatus"

    invoke-static {v0}, LX/07eH;->A0A(Ljava/lang/String;)Landroid/net/Uri;

    move-result-object v0

    sput-object v0, LX/085T;->A05:Landroid/net/Uri;

    const-string v0, "content://com.facebook.lite.ClientMessagePushDedupInfoProvider/mutestatus"

    invoke-static {v0}, LX/07eH;->A0A(Ljava/lang/String;)Landroid/net/Uri;

    move-result-object v0

    sput-object v0, LX/085T;->A00:Landroid/net/Uri;

    const-string v0, "content://com.facebook.katana.ClientMessagePushDedupInfoProvider/userfriendship"

    invoke-static {v0}, LX/07eH;->A0A(Ljava/lang/String;)Landroid/net/Uri;

    move-result-object v0

    sput-object v0, LX/085T;->A04:Landroid/net/Uri;

    const-string v0, "content://com.facebook.wakizashi.ClientMessagePushDedupInfoProvider/userfriendship"

    invoke-static {v0}, LX/07eH;->A0A(Ljava/lang/String;)Landroid/net/Uri;

    move-result-object v0

    sput-object v0, LX/085T;->A02:Landroid/net/Uri;

    const-string v0, "content://com.facebook.orca.ClientMessagePushDedupInfoProvider/userfriendship"

    invoke-static {v0}, LX/07eH;->A0A(Ljava/lang/String;)Landroid/net/Uri;

    move-result-object v0

    sput-object v0, LX/085T;->A06:Landroid/net/Uri;

    return-void
.end method

```

## smali*/com/facebook/messaging/push/dedup/provider/ClientMessagePushDedupInfoProvider$Impl.smali

```smali
.class public final Lcom/facebook/messaging/push/dedup/provider/ClientMessagePushDedupInfoProvider$Impl;
.super Lcom/facebook/secure/content/delegate/SameKeyContentProviderDelegate;
.source ""


# instance fields
.field public A00:Landroid/database/sqlite/SQLiteDatabase;

.field public final A01:Landroid/content/UriMatcher;


# direct methods
.method public constructor <init>(LX/00c6;)V
    .locals 6

    const/4 v0, 0x0

    invoke-static {p1, v0}, LX/00Vj;->A0F(Ljava/lang/Object;I)V

    invoke-direct {p0, p1}, Lcom/facebook/secure/content/delegate/SameKeyContentProviderDelegate;-><init>(LX/00c6;)V

    const/4 v0, -0x1

    new-instance v5, Landroid/content/UriMatcher;

    invoke-direct {v5, v0}, Landroid/content/UriMatcher;-><init>(I)V

    const-string v4, "com.facebook.katana.ClientMessagePushDedupInfoProvider"

    const-string v1, "/mutestatus"

    const/4 v0, 0x1

    invoke-virtual {v5, v4, v1, v0}, Landroid/content/UriMatcher;->addURI(Ljava/lang/String;Ljava/lang/String;I)V

    const-string v3, "com.facebook.wakizashi.ClientMessagePushDedupInfoProvider"

    invoke-virtual {v5, v3, v1, v0}, Landroid/content/UriMatcher;->addURI(Ljava/lang/String;Ljava/lang/String;I)V

    const-string v2, "com.facebook.orca.ClientMessagePushDedupInfoProvider"

    invoke-virtual {v5, v2, v1, v0}, Landroid/content/UriMatcher;->addURI(Ljava/lang/String;Ljava/lang/String;I)V

    const-string v1, "/userfriendship"

    const/4 v0, 0x2

    invoke-virtual {v5, v4, v1, v0}, Landroid/content/UriMatcher;->addURI(Ljava/lang/String;Ljava/lang/String;I)V

    invoke-virtual {v5, v3, v1, v0}, Landroid/content/UriMatcher;->addURI(Ljava/lang/String;Ljava/lang/String;I)V

    invoke-virtual {v5, v2, v1, v0}, Landroid/content/UriMatcher;->addURI(Ljava/lang/String;Ljava/lang/String;I)V

    iput-object v5, p0, Lcom/facebook/messaging/push/dedup/provider/ClientMessagePushDedupInfoProvider$Impl;->A01:Landroid/content/UriMatcher;

    return-void

.end method
```

### smali_classes7/X/0BwX.smali
- `sget-object v4, LX/085T;->A03:Landroid/net/Uri;`
### smali_classes4/X/06r1.smali
- `sget-object v12, LX/085T;->A03:Landroid/net/Uri;`
- `sget-object v9, LX/085T;->A03:Landroid/net/Uri;`
### smali_classes25/com/facebook/pogopreloaders/pog_thumbnail_ttrc/POG_THUMBNAIL_TTRCAUTO_500Preloader.smali
- `const-class v0, Lcom/facebook/messaging/push/dedup/provider/ClientMessagePushDedupInfoProvider$Impl;`
### smali_classes25/com/facebook/pogopreloaders/pog_thumbnail_ttrc/POG_THUMBNAIL_TTRCAUTO_5000Preloader.smali
- `const-class v0, Lcom/facebook/messaging/push/dedup/provider/ClientMessagePushDedupInfoProvider$Impl;`
### smali_classes25/com/facebook/pogopreloaders/pog_thumbnail_ttrc/POG_THUMBNAIL_TTRCAUTO_100Preloader.smali
- `const-class v0, Lcom/facebook/messaging/push/dedup/provider/ClientMessagePushDedupInfoProvider$Impl;`
### smali_classes2/X/01a3.smali
- `const-string/jumbo v0, "com.facebook.permission.prod.FB_APP_COMMUNICATION"`
### smali/X/0052.smali
- `const-string v0, "com.facebook.permission.%s.FB_APP_COMMUNICATION"`
### smali/X/017C.smali
- `const-string v6, "com.facebook.permission.prod.FB_APP_COMMUNICATION"`
### smali/com/facebook/messaging/push/dedup/provider/ClientMessagePushDedupInfoProvider.smali
- `.class public final Lcom/facebook/messaging/push/dedup/provider/ClientMessagePushDedupInfoProvider;`
### smali_classes6/X/0ARY.smali
- `sget-object v6, LX/085T;->A03:Landroid/net/Uri;`
### smali_classes6/X/085T.smali
- `const-string v1, "content://com.facebook.katana.ClientMessagePushDedupInfoProvider/mutestatus"`
- `sput-object v0, LX/085T;->A03:Landroid/net/Uri;`
- `const-string v0, "content://com.facebook.wakizashi.ClientMessagePushDedupInfoProvider/mutestatus"`
- `const-string v0, "content://com.facebook.orca.ClientMessagePushDedupInfoProvider/mutestatus"`
- `const-string v0, "content://com.facebook.lite.ClientMessagePushDedupInfoProvider/mutestatus"`
- `const-string v0, "content://com.facebook.katana.ClientMessagePushDedupInfoProvider/userfriendship"`
- `const-string v0, "content://com.facebook.wakizashi.ClientMessagePushDedupInfoProvider/userfriendship"`
- `const-string v0, "content://com.facebook.orca.ClientMessagePushDedupInfoProvider/userfriendship"`
### smali_classes6/X/09ce.smali
- `sget-object v4, LX/085T;->A03:Landroid/net/Uri;`
### smali_classes6/X/09cf.smali
- `sget-object v4, LX/085T;->A03:Landroid/net/Uri;`
### smali_classes6/com/facebook/messaging/push/dedup/provider/ClientMessagePushDedupInfoProvider$Impl.smali
- `.class public final Lcom/facebook/messaging/push/dedup/provider/ClientMessagePushDedupInfoProvider$Impl;`
- `const-string v4, "com.facebook.katana.ClientMessagePushDedupInfoProvider"`
- `const-string v3, "com.facebook.wakizashi.ClientMessagePushDedupInfoProvider"`
- `const-string v2, "com.facebook.orca.ClientMessagePushDedupInfoProvider"`
- `iput-object v5, p0, Lcom/facebook/messaging/push/dedup/provider/ClientMessagePushDedupInfoProvider$Impl;->A01:Landroid/content/UriMatcher;`
- `iget-object v0, p0, Lcom/facebook/messaging/push/dedup/provider/ClientMessagePushDedupInfoProvider$Impl;->A01:Landroid/content/UriMatcher;`
- `iget-object v2, p0, Lcom/facebook/messaging/push/dedup/provider/ClientMessagePushDedupInfoProvider$Impl;->A00:Landroid/database/sqlite/SQLiteDatabase;`
- `const-string v1, "ClientMessagePushDedupInfoProvider"`
- `invoke-direct {p0, p1}, Lcom/facebook/messaging/push/dedup/provider/ClientMessagePushDedupInfoProvider$Impl;->A00(Landroid/net/Uri;)Ljava/lang/String;`
- `const-string v1, "ClientMessagePushDedupInfoProvider"`
- `iget-object v1, p0, Lcom/facebook/messaging/push/dedup/provider/ClientMessagePushDedupInfoProvider$Impl;->A00:Landroid/database/sqlite/SQLiteDatabase;`
- `invoke-direct {p0, p1}, Lcom/facebook/messaging/push/dedup/provider/ClientMessagePushDedupInfoProvider$Impl;->A00(Landroid/net/Uri;)Ljava/lang/String;`
- `const-string v1, "ClientMessagePushDedupInfoProvider"`
- `iget-object v0, p0, Lcom/facebook/messaging/push/dedup/provider/ClientMessagePushDedupInfoProvider$Impl;->A00:Landroid/database/sqlite/SQLiteDatabase;`
- `invoke-direct {p0, p1}, Lcom/facebook/messaging/push/dedup/provider/ClientMessagePushDedupInfoProvider$Impl;->A00(Landroid/net/Uri;)Ljava/lang/String;`
- `iget-object v2, p0, Lcom/facebook/messaging/push/dedup/provider/ClientMessagePushDedupInfoProvider$Impl;->A00:Landroid/database/sqlite/SQLiteDatabase;`
- `const-string v1, "ClientMessagePushDedupInfoProvider"`
- `iget-object v3, p0, Lcom/facebook/messaging/push/dedup/provider/ClientMessagePushDedupInfoProvider$Impl;->A00:Landroid/database/sqlite/SQLiteDatabase;`
- `const-string v1, "ClientMessagePushDedupInfoProvider"`
- `invoke-direct {p0, p1}, Lcom/facebook/messaging/push/dedup/provider/ClientMessagePushDedupInfoProvider$Impl;->A00(Landroid/net/Uri;)Ljava/lang/String;`
- `iput-object v0, p0, Lcom/facebook/messaging/push/dedup/provider/ClientMessagePushDedupInfoProvider$Impl;->A00:Landroid/database/sqlite/SQLiteDatabase;`
- `const-string v1, "ClientMessagePushDedupInfoProvider"`
- `const-string v1, "ClientMessagePushDedupInfoProvider"`
### smali_classes6/com/facebook/messaging/push/dedup/appjob/MuteStatusUpdateAppJob.smali
- `sget-object v7, LX/085T;->A03:Landroid/net/Uri;`
