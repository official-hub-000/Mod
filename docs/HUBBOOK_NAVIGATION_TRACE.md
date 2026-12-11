# HubBook navigation rendering trace

Static evidence from the last reported working HubBook build. It does not identify which UI Facebook enables for a particular account.

## Icon resource ID references

- `0x7f190de5`: **2** literal references
  - `smali_classes2/X/01ds.smali:21884` `const p0, 0x7f190de5`
  - `smali_classes6/X/087w.smali:14326` `const p0, 0x7f190de5`
- `0x7f190de6`: **2** literal references
  - `smali_classes2/X/01ds.smali:21879` `const p0, 0x7f190de6`
  - `smali_classes6/X/087w.smali:22573` `const v1, 0x7f190de6`
- `0x7f190dde`: **5** literal references
  - `smali_classes17/X/0flP.smali:28` `const v8, 0x7f190dde`
  - `smali_classes17/X/0flh.smali:57` `const v13, 0x7f190dde`
  - `smali_classes17/X/0gKy.smali:84` `const v1, 0x7f190dde`
  - `smali_classes2/X/01ds.smali:4671` `const p0, 0x7f190dde`
  - `smali_classes6/X/087w.smali:10770` `const v0, 0x7f190dde`
- `0x7f190de9`: **3** literal references
  - `smali_classes12/X/0OhM.smali:76` `const v7, 0x7f190de9`
  - `smali_classes2/X/01ds.smali:4656` `const p0, 0x7f190de9`
  - `smali_classes6/X/087w.smali:589` `const p0, 0x7f190de9`
- `0x7f190dba`: **2** literal references
  - `smali_classes2/X/01ds.smali:4806` `const p0, 0x7f190dba`
  - `smali_classes6/X/087w.smali:8615` `const v0, 0x7f190dba`
- `0x7f190dbd`: **2** literal references
  - `smali_classes2/X/01ds.smali:21889` `const p0, 0x7f190dbd`
  - `smali_classes6/X/087w.smali:13701` `const p0, 0x7f190dbd`
- `0x7f1909b6`: **6** literal references
  - `smali_classes12/X/0Pqt.smali:93` `const v0, 0x7f1909b6`
  - `smali_classes17/X/0fkS.smali:1753` `const v0, 0x7f1909b6`
  - `smali_classes17/X/0gNT.smali:326` `const v0, 0x7f1909b6`
  - `smali_classes17/com/facebook/feed/storyunderstanding/StoryUnderstandingFragment.smali:720` `const v0, 0x7f1909b6`
  - `smali_classes2/X/01ds.smali:22079` `const p0, 0x7f1909b6`
  - `smali_classes6/X/087w.smali:11370` `const v0, 0x7f1909b6`
- `0x7f1909b9`: **6** literal references
  - `smali_classes12/X/0Pqt.smali:61` `const v0, 0x7f1909b9`
  - `smali_classes15/X/0Yqz.smali:584` `const v6, 0x7f1909b9`
  - `smali_classes2/X/01ds.smali:22064` `const p0, 0x7f1909b9`
  - `smali_classes23/X/10lF.smali:3783` `const v0, 0x7f1909b9`
  - `smali_classes6/X/087w.smali:21708` `const v1, 0x7f1909b9`
  - `smali_classes7/X/0B3q.smali:3020` `const v5, 0x7f1909b9`

## Navigation-related classes (bounded sample)

### `smali_classes12/X/0Npk.smali`

- `.class public final LX/0Npk;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "GroupsTabGroupListFragment"`
- `.field public A00:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public A01:LX/0pim;`
- `.field public A02:Ljava/lang/String;`
- `.field public A03:LX/022j;`
- `.field public final A04:LX/0b49;`
- `.field public final A05:LX/01CA;`
- `.field public final A06:LX/01CA;`
- `.method public constructor <init>()V`
- `.method public final synthetic analyticsProviderEnabled()Z`
- `.method public final getAnalyticsName()Ljava/lang/String;`
- `.method public final getScrollingViewProxy()LX/03gX;`
- `.method public final initNavBarConfig()V`
- `.method public final isScrolledToTop()Z`
- `.method public final onActivityResult(IILandroid/content/Intent;)V`
- `.method public final onCreateView(Landroid/view/LayoutInflater;Landroid/view/ViewGroup;Landroid/os/Bundle;)Landroid/view/View;`
- `.method public final onDestroy()V`
- `.method public final onFragmentCreate(Landroid/os/Bundle;)V`
- `.method public final onTabReselection()Z`
- `.method public final onViewCreated(Landroid/view/View;Landroid/os/Bundle;)V`
- `.method public final scrollToTop()V`
- `.method public final shouldInitializeNavBar()Z`

### `smali_classes12/X/0Npl.smali`

- `.class public final LX/0Npl;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "FundraiserChallengePageFragment"`
- `.field public A00:LX/02RG;`
- `.field public A01:LX/00xd;`
- `.field public A02:Lcom/facebook/auth/usersession/FbUserSession;`
- `.method public constructor <init>()V`
- `.method public final DrI()I`
- `.method public final Drg()I`
- `.method public final synthetic analyticsProviderEnabled()Z`
- `.method public final getAnalyticsName()Ljava/lang/String;`
- `.method public final getSutroTransitionConfig()LX/09Kv;`
- `.method public final initNavBarConfig()V`
- `.method public final onFragmentCreate(Landroid/os/Bundle;)V`
- `.method public final onStart()V`
- `.method public final shouldInitializeNavBar()Z`

### `smali_classes12/X/0Npm.smali`

- `.class public final LX/0Npm;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "FundraiserPageFragment"`
- `.field public A00:LX/02RG;`
- `.field public A01:LX/07Y5;`
- `.field public A02:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public A03:LX/0Pkh;`
- `.method public constructor <init>()V`
- `.method public final DrI()I`
- `.method public final Drg()I`
- `.method public final synthetic analyticsProviderEnabled()Z`
- `.method public final getAnalyticsName()Ljava/lang/String;`
- `.method public final getSutroTransitionConfig()LX/09Kv;`
- `.method public final initNavBarConfig()V`
- `.method public final onCreateView(Landroid/view/LayoutInflater;Landroid/view/ViewGroup;Landroid/os/Bundle;)Landroid/view/View;`
- `.method public final onFragmentCreate(Landroid/os/Bundle;)V`
- `.method public final onStart()V`
- `.method public final shouldInitializeNavBar()Z`

### `smali_classes12/X/0O0U.smali`

- `.class public final LX/0O0U;`
- `.field public static final A03:Lcom/facebook/common/callercontext/CallerContext;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "FBBSCContainerFragment"`
- `.field public A00:Lcom/facebook/navigation/navbar/NavigationBar;`
- `.field public final A01:LX/00xe;`
- `.field public final A02:Lkotlin/jvm/functions/Function1;`
- `.method public static constructor <clinit>()V`
- `.method public constructor <init>()V`
- `.method public final initNavBarConfig()V`
- `.method public final onCreateView(Landroid/view/LayoutInflater;Landroid/view/ViewGroup;Landroid/os/Bundle;)Landroid/view/View;`
- `.method public final onResume()V`
- `.method public final shouldInitializeNavBar()Z`
- Line 16: `.field public A00:Lcom/facebook/navigation/navbar/NavigationBar;`
- Line 97: `check-cast v0, Lcom/facebook/navigation/navbar/NavigationBar;`
- Line 101: `iput-object v0, p0, LX/0O0U;->A00:Lcom/facebook/navigation/navbar/NavigationBar;`
- Line 111: `iget-object v9, p0, LX/0O0U;->A00:Lcom/facebook/navigation/navbar/NavigationBar;`
- Line 134: `invoke-virtual/range {v3 .. v10}, LX/02Le;->A0F(Landroid/view/View;Landroid/view/ViewStub;Landroid/view/ViewStub;Landroid/view/Window;Landroidx/fragment/app/Fragment;Lcom/facebook/navigation/navbar/NavigationBar;Z)V`

### `smali_classes12/X/0Ous.smali`

- `.class public final LX/0Ous;`
- `.field public static final synthetic A0R:[LX/00vt;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "FBPayBottomSheetDialogFragment"`
- `.field public A00:Landroid/widget/FrameLayout;`
- `.field public A01:Landroid/widget/ImageView;`
- `.field public A02:Landroid/widget/ProgressBar;`
- `.field public A03:Landroidx/constraintlayout/widget/ConstraintLayout;`
- `.field public A04:Landroidx/constraintlayout/widget/ConstraintLayout;`
- `.field public A05:Landroidx/fragment/app/Fragment;`
- `.field public A06:Lcom/facebookpay/widget/navibar/NavigationBar;`
- `.field public A07:Z`
- `.field public A08:Landroid/os/Bundle;`
- `.field public A09:Landroid/view/ContextThemeWrapper;`
- `.field public A0A:Ljava/lang/String;`
- `.field public final A0B:LX/039o;`
- `.field public final A0C:LX/039o;`
- `.field public final A0D:LX/039o;`
- `.field public final A0E:LX/039o;`
- `.field public final A0F:LX/039o;`
- `.field public final A0G:LX/039o;`
- `.field public final A0H:LX/039o;`
- `.field public final A0I:LX/039o;`
- `.field public final A0J:LX/039o;`
- `.field public final A0K:LX/039o;`
- Line 25: `.field public A06:Lcom/facebookpay/widget/navibar/NavigationBar;`
- Line 565: `check-cast v0, Lcom/facebookpay/widget/navibar/NavigationBar;`
- Line 567: `iput-object v0, p0, LX/0Ous;->A06:Lcom/facebookpay/widget/navibar/NavigationBar;`
- Line 613: `iget-object v1, p0, LX/0Ous;->A06:Lcom/facebookpay/widget/navibar/NavigationBar;`

### `smali_classes12/X/0QBk.smali`

- `.class public final LX/0QBk;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "FBProfileGemstoneReactModule$onExitOnboardingFlowAndPermanentlyHideTab$1"`
- `.field public final synthetic A00:Lcom/facebook/fbreact/gemstone/onboarding/FBProfileGemstoneReactModule;`
- `.method public constructor <init>(Lcom/facebook/fbreact/gemstone/onboarding/FBProfileGemstoneReactModule;)V`
- `.method public final run()V`
- Line 67: `invoke-virtual/range {v5 .. v10}, LX/0oPG;->A00(Lcom/facebook/auth/usersession/FbUserSession;Lcom/facebook/navigation/tabbar/state/model/TabTag;Ljava/lang/Integer;Ljava/lang/String;Ljava/lang/String;)V`

### `smali_classes12/X/0QED.smali`

- `.class public final LX/0QED;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "FBProfileGemstoneReactModule$onExitOnboardingFlowToDatingTabWithDeleteTab$1"`
- `.field public final synthetic A00:Lcom/facebook/fbreact/gemstone/onboarding/FBProfileGemstoneReactModule;`
- `.field public final synthetic A01:Z`
- `.method public constructor <init>(Lcom/facebook/fbreact/gemstone/onboarding/FBProfileGemstoneReactModule;Z)V`
- `.method public final run()V`
- Line 75: `invoke-virtual/range {v5 .. v10}, LX/0oPG;->A00(Lcom/facebook/auth/usersession/FbUserSession;Lcom/facebook/navigation/tabbar/state/model/TabTag;Ljava/lang/Integer;Ljava/lang/String;Ljava/lang/String;)V`

### `smali_classes12/X/0QGJ.smali`

- `.class public final LX/0QGJ;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "GroupsChatRoomNavigationBar$runBottomSheetViewAction$1"`
- `.field public final synthetic A00:Landroid/content/Context;`
- `.field public final synthetic A01:LX/0zcs;`
- `.field public final synthetic A02:LX/08YL;`
- `.method public constructor <init>(Landroid/content/Context;LX/0zcs;LX/08YL;)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "GroupsChatRoomNavigationBar$runBottomSheetViewAction$1"`

### `smali_classes12/com/facebook/fandom/communityspace/navigation/CommunitySpaceNavBarHelper.smali`

- `.class public final Lcom/facebook/fandom/communityspace/navigation/CommunitySpaceNavBarHelper;`
- `.method public constructor <init>()V`
- `.method public final A03(Landroid/content/Context;Landroid/content/Intent;LX/0InK;)Landroid/content/Intent;`

### `smali_classes12/com/facebook/fanhub/individualcreator/componenthelper/FanHubCustomNavBarComponentHelper.smali`

- `.class public final Lcom/facebook/fanhub/individualcreator/componenthelper/FanHubCustomNavBarComponentHelper;`
- `.method public constructor <init>()V`
- `.method public final A03(Landroid/content/Context;Landroid/content/Intent;LX/0InK;)Landroid/content/Intent;`

### `smali_classes12/com/facebook/navigation/tabbar/ui/tabcustomization/TabCustomizationNotifLandingPageFragment.smali`

- `.class public final Lcom/facebook/navigation/tabbar/ui/tabcustomization/TabCustomizationNotifLandingPageFragment;`
- `.field public A00:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public A01:LX/01QY;`
- `.field public A02:Lcom/facebook/litho/LithoView;`
- `.field public A03:Lcom/facebook/navigation/tabbar/state/model/TabTag;`
- `.field public A04:LX/0Oyw;`
- `.field public final A05:LX/00xe;`
- `.field public final A06:LX/00xe;`
- `.field public final A07:LX/00xe;`
- `.method public constructor <init>()V`
- `.method private final A03()V`
- `.method public final initNavBarConfig()V`
- `.method public final onCreateView(Landroid/view/LayoutInflater;Landroid/view/ViewGroup;Landroid/os/Bundle;)Landroid/view/View;`
- `.method public final onFragmentCreate(Landroid/os/Bundle;)V`
- `.method public final onStart()V`
- `.method public final shouldInitializeNavBar()Z`
- Line 1: `.class public final Lcom/facebook/navigation/tabbar/ui/tabcustomization/TabCustomizationNotifLandingPageFragment;`
- Line 16: `.field public A03:Lcom/facebook/navigation/tabbar/state/model/TabTag;`
- Line 35: `iget-object v0, p0, Lcom/facebook/navigation/tabbar/ui/tabcustomization/TabCustomizationNotifLandingPageFragment;->A00:Lcom/facebook/auth/usersession/FbUserSession;`
- Line 52: `iput-object v0, p0, Lcom/facebook/navigation/tabbar/ui/tabcustomization/TabCustomizationNotifLandingPageFragment;->A06:LX/00xe;`
- Line 60: `iput-object v0, p0, Lcom/facebook/navigation/tabbar/ui/tabcustomization/TabCustomizationNotifLandingPageFragment;->A05:LX/00xe;`
- Line 66: `iput-object v0, p0, Lcom/facebook/navigation/tabbar/ui/tabcustomization/TabCustomizationNotifLandingPageFragment;->A07:LX/00xe;`
- Line 101: `iget-object v0, p0, Lcom/facebook/navigation/tabbar/ui/tabcustomization/TabCustomizationNotifLandingPageFragment;->A04:LX/0Oyw;`
- Line 184: `iput-object v0, p0, Lcom/facebook/navigation/tabbar/ui/tabcustomization/TabCustomizationNotifLandingPageFragment;->A01:LX/01QY;`
- Line 194: `iput-object v0, p0, Lcom/facebook/navigation/tabbar/ui/tabcustomization/TabCustomizationNotifLandingPageFragment;->A02:Lcom/facebook/litho/LithoView;`
- Line 200: `iget-object v0, p0, Lcom/facebook/navigation/tabbar/ui/tabcustomization/TabCustomizationNotifLandingPageFragment;->A05:LX/00xe;`
- Line 214: `invoke-direct {p0}, Lcom/facebook/navigation/tabbar/ui/tabcustomization/TabCustomizationNotifLandingPageFragment;->A03()V`
- Line 223: `iget-object v4, p0, Lcom/facebook/navigation/tabbar/ui/tabcustomization/TabCustomizationNotifLandingPageFragment;->A04:LX/0Oyw;`

### `smali_classes13/X/0T49.smali`

- `.class public final LX/0T49;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "FbBloksScreenFragment$hideNavBar$1"`
- `.field public final synthetic A00:LX/09Vp;`
- `.method public constructor <init>(LX/09Vp;)V`
- `.method public final run()V`

### `smali_classes15/X/0ajb.smali`

- `.class public final LX/0ajb;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "FeedFiltersTabBarController$hideTabs$1$1"`
- `.field public final synthetic A00:LX/0aJk;`
- `.method public constructor <init>(LX/0aJk;)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "FeedFiltersTabBarController$hideTabs$1$1"`

### `smali_classes15/X/0ajc.smali`

- `.class public final LX/0ajc;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "FeedFiltersTabBarController$hideTabs$1$2"`
- `.field public final synthetic A00:LX/0aJk;`
- `.method public constructor <init>(LX/0aJk;)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "FeedFiltersTabBarController$hideTabs$1$2"`

### `smali_classes15/X/0ajd.smali`

- `.class public final LX/0ajd;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "FeedFiltersTabBarController$hideTabs$1"`
- `.field public final synthetic A00:LX/0aJk;`
- `.method public constructor <init>(LX/0aJk;)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "FeedFiltersTabBarController$hideTabs$1"`

### `smali_classes15/X/0aje.smali`

- `.class public final LX/0aje;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "FeedFiltersTabBarController$showTabs$1$1"`
- `.field public final synthetic A00:LX/0aJk;`
- `.method public constructor <init>(LX/0aJk;)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "FeedFiltersTabBarController$showTabs$1$1"`

### `smali_classes15/X/0ajf.smali`

- `.class public final LX/0ajf;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "FeedFiltersTabBarController$showTabs$1$2"`
- `.field public final synthetic A00:LX/0aJk;`
- `.method public constructor <init>(LX/0aJk;)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "FeedFiltersTabBarController$showTabs$1$2"`

### `smali_classes15/X/0am0.smali`

- `.class public final LX/0am0;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "FeedFiltersTabBarController$showTabs$1"`
- `.field public final synthetic A00:LX/0aJk;`
- `.field public final synthetic A01:Z`
- `.method public constructor <init>(LX/0aJk;Z)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "FeedFiltersTabBarController$showTabs$1"`

### `smali_classes16/X/0bhN.smali`

- `.class public final LX/0bhN;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "PermalinkResharesListFragment"`
- `.field public A00:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public A01:LX/02cv;`
- `.field public A02:Ljava/lang/String;`
- `.field public A03:LX/06RH;`
- `.field public final A04:LX/00xe;`
- `.field public final A05:LX/00xe;`
- `.field public final A06:LX/0eHe;`
- `.method public constructor <init>()V`
- `.method public final synthetic analyticsProviderEnabled()Z`
- `.method public final getAnalyticsName()Ljava/lang/String;`
- `.method public final initNavBarConfig()V`
- `.method public final onCreateView(Landroid/view/LayoutInflater;Landroid/view/ViewGroup;Landroid/os/Bundle;)Landroid/view/View;`
- `.method public final onFragmentCreate(Landroid/os/Bundle;)V`
- `.method public final shouldInitializeNavBar()Z`

### `smali_classes16/X/0bhz.smali`

- `.class public final LX/0bhz;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "AlbumPeopleFragment"`
- `.field public A00:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public A01:LX/04PT;`
- `.field public final A02:LX/00xe;`
- `.field public final A03:LX/00xe;`
- `.method public constructor <init>()V`
- `.method public final initNavBarConfig()V`
- `.method public final onActivityResult(IILandroid/content/Intent;)V`
- `.method public final onCreateView(Landroid/view/LayoutInflater;Landroid/view/ViewGroup;Landroid/os/Bundle;)Landroid/view/View;`
- `.method public final onFragmentCreate(Landroid/os/Bundle;)V`
- `.method public final shouldInitializeNavBar()Z`

### `smali_classes16/X/0bi1.smali`

- `.class public final LX/0bi1;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "FbShortsInterestTopicSettingFragment"`
- `.field public A00:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public A01:LX/0emh;`
- `.field public A02:LX/01QY;`
- `.field public A03:Lcom/google/common/collect/ImmutableList;`
- `.field public final A04:LX/00xe;`
- `.method public constructor <init>()V`
- `.method public final initNavBarConfig()V`
- `.method public final onCreateView(Landroid/view/LayoutInflater;Landroid/view/ViewGroup;Landroid/os/Bundle;)Landroid/view/View;`
- `.method public final onFragmentCreate(Landroid/os/Bundle;)V`
- `.method public final onViewCreated(Landroid/view/View;Landroid/os/Bundle;)V`
- `.method public final shouldInitializeNavBar()Z`

### `smali_classes16/X/0bi3.smali`

- `.class public final LX/0bi3;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "ExternalShareComposerSelectorFragment"`
- `.field public A00:LX/0SUN;`
- `.field public final A01:LX/00xe;`
- `.method public constructor <init>()V`
- `.method public final initNavBarConfig()V`
- `.method public final onCreateView(Landroid/view/LayoutInflater;Landroid/view/ViewGroup;Landroid/os/Bundle;)Landroid/view/View;`
- `.method public final onStart()V`
- `.method public final onStop()V`
- `.method public final onViewCreated(Landroid/view/View;Landroid/os/Bundle;)V`
- `.method public final shouldInitializeNavBar()Z`

### `smali_classes16/X/0bi6.smali`

- `.class public final LX/0bi6;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "NotificationSettingsEmailFragment"`
- `.field public A00:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public A01:LX/0klN;`
- `.field public A02:LX/0IT6;`
- `.field public A03:LX/0hG3;`
- `.field public A04:LX/0dng;`
- `.field public final A05:LX/07KT;`
- `.field public final A06:LX/01CA;`
- `.field public final A07:Ljava/util/List;`
- `.field public final A08:LX/0bjU;`
- `.field public final A09:LX/0da0;`
- `.method public constructor <init>()V`
- `.method public final initNavBarConfig()V`
- `.method public final onCreateView(Landroid/view/LayoutInflater;Landroid/view/ViewGroup;Landroid/os/Bundle;)Landroid/view/View;`
- `.method public final onFragmentCreate(Landroid/os/Bundle;)V`
- `.method public final onPause()V`
- `.method public final onResume()V`
- `.method public final onStart()V`
- `.method public final shouldInitializeNavBar()Z`

### `smali_classes16/X/0bi7.smali`

- `.class public final LX/0bi7;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "GifPickerFragment"`
- `.field public A00:Landroid/os/Parcelable;`
- `.field public A01:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public A02:Lcom/facebook/ipc/composer/config/ComposerConfiguration;`
- `.field public A03:Ljava/lang/String;`
- `.field public A04:LX/02Le;`
- `.field public A05:LX/02RG;`
- `.field public final A06:LX/00xe;`
- `.method public constructor <init>()V`
- `.method public final initNavBarConfig()V`
- `.method public final onActivityResult(IILandroid/content/Intent;)V`
- `.method public final onCreateView(Landroid/view/LayoutInflater;Landroid/view/ViewGroup;Landroid/os/Bundle;)Landroid/view/View;`
- `.method public final onDestroyView()V`
- `.method public final onFragmentCreate(Landroid/os/Bundle;)V`
- `.method public final onResume()V`
- `.method public final onSaveInstanceState(Landroid/os/Bundle;)V`
- `.method public final shouldInitializeNavBar()Z`
- Line 197: `check-cast v1, Lcom/facebook/navigation/navbar/NavigationBar;`
- Line 217: `invoke-virtual/range {v6 .. v13}, LX/02Le;->A0F(Landroid/view/View;Landroid/view/ViewStub;Landroid/view/ViewStub;Landroid/view/Window;Landroidx/fragment/app/Fragment;Lcom/facebook/navigation/navbar/NavigationBar;Z)V`

### `smali_classes16/X/0biH.smali`

- `.class public final LX/0biH;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "FbShortsIGProfileWrapperFragment"`
- `.field public final A00:LX/01CA;`
- `.field public final A01:LX/01CA;`
- `.method public constructor <init>()V`
- `.method public final initNavBarConfig()V`
- `.method public final synthetic isNavigationAnalyticsOptOutEnabled()Z`
- `.method public final onCreateView(Landroid/view/LayoutInflater;Landroid/view/ViewGroup;Landroid/os/Bundle;)Landroid/view/View;`
- `.method public final onViewCreated(Landroid/view/View;Landroid/os/Bundle;)V`
- `.method public final shouldInitializeNavBar()Z`
- Line 154: `check-cast v7, Lcom/facebook/navigation/navbar/NavigationBar;`
- Line 178: `invoke-virtual/range {v1 .. v8}, LX/02Le;->A0F(Landroid/view/View;Landroid/view/ViewStub;Landroid/view/ViewStub;Landroid/view/Window;Landroidx/fragment/app/Fragment;Lcom/facebook/navigation/navbar/NavigationBar;Z)V`

### `smali_classes16/X/0biI.smali`

- `.class public final LX/0biI;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "PandoraTabPagerFragment"`
- `.field public A00:I`
- `.field public A01:Landroidx/viewpager/widget/ViewPager;`
- `.field public A02:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public A03:Lcom/facebook/navigation/navbar/NavigationBar;`
- `.field public A04:LX/0duu;`
- `.field public A05:LX/0e45;`
- `.field public A06:Ljava/lang/String;`
- `.field public A07:Ljava/lang/String;`
- `.field public A08:I`
- `.field public A09:Landroid/view/ViewStub;`
- `.field public A0A:Lcom/facebook/auth/viewercontext/ViewerContext;`
- `.field public A0B:Lcom/facebook/common/callercontext/CallerContext;`
- `.field public A0C:LX/0Nd3;`
- `.field public A0D:LX/0qY4;`
- `.field public A0E:LX/0GLj;`
- `.field public A0F:LX/0bdJ;`
- `.field public A0G:LX/0dux;`
- `.field public A0H:Lcom/google/common/collect/ImmutableList;`
- `.field public final A0I:LX/02H2;`
- `.field public final A0J:LX/00xd;`
- `.field public final A0K:LX/00xd;`
- `.field public final A0L:LX/00xd;`
- Line 28: `.field public A03:Lcom/facebook/navigation/navbar/NavigationBar;`
- Line 1128: `new-instance v9, Lcom/facebook/navigation/navbar/NavigationBar;`
- Line 1130: `invoke-direct {v9, v2}, Lcom/facebook/navigation/navbar/NavigationBar;-><init>(Landroid/content/Context;)V`
- Line 1132: `iput-object v9, v3, LX/0biI;->A03:Lcom/facebook/navigation/navbar/NavigationBar;`
- Line 1160: `iget-object v9, v3, LX/0biI;->A03:Lcom/facebook/navigation/navbar/NavigationBar;`
- Line 1445: `iget-object v1, v3, LX/0biI;->A03:Lcom/facebook/navigation/navbar/NavigationBar;`
- Line 2102: `iget-object v0, p0, LX/0biI;->A03:Lcom/facebook/navigation/navbar/NavigationBar;`
- Line 2114: `iget-object v9, p0, LX/0biI;->A03:Lcom/facebook/navigation/navbar/NavigationBar;`
- Line 2128: `invoke-virtual/range {v3 .. v10}, LX/02Le;->A0F(Landroid/view/View;Landroid/view/ViewStub;Landroid/view/ViewStub;Landroid/view/Window;Landroidx/fragment/app/Fragment;Lcom/facebook/navigation/navbar/NavigationBar;Z)V`

### `smali_classes16/X/0bjp.smali`

- `.class public LX/0bjp;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "GemstoneReactNativeHomeFragment"`
- `.field public A00:Lcom/facebook/sharedinterfaces/gemstone/logging/GemstoneLoggingData;`
- `.field public A01:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public final A02:LX/0dz9;`
- `.method public constructor <init>()V`
- `.method public final A0Q()LX/048K;`
- `.method public final A0g()Z`
- `.method public final getAnalyticsExtraData()Ljava/util/Map;`
- `.method public final getAnalyticsName()Ljava/lang/String;`
- `.method public final initNavBarConfig()V`
- `.method public final onFragmentCreate(Landroid/os/Bundle;)V`
- `.method public final onPause()V`
- `.method public final onResume()V`
- `.method public final shouldInitializeNavBar()Z`

### `smali_classes16/X/0bjt.smali`

- `.class public final LX/0bjt;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "SaveDashboardReactFragment"`
- `.field public A00:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public final A01:LX/00xd;`
- `.field public final A02:LX/00xd;`
- `.method public constructor <init>()V`
- `.method public final getScrollAwayContentFragmentConfig()LX/038c;`
- `.method public final synthetic getSurface()LX/04Qv;`
- `.method public final initNavBarConfig()V`
- `.method public final onFragmentCreate(Landroid/os/Bundle;)V`
- `.method public final onViewCreated(Landroid/view/View;Landroid/os/Bundle;)V`
- `.method public final shouldInitializeNavBar()Z`

### `smali_classes16/X/0eR4.smali`

- `.class public final LX/0eR4;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "GemstoneWelcomeScreenNavBarRefresher$onWelcomeScreenChanged$1$1"`
- `.field public final synthetic A00:LX/0dz9;`
- `.method public constructor <init>(LX/0dz9;)V`
- `.method public final run()V`

### `smali_classes16/X/0eR5.smali`

- `.class public final LX/0eR5;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "GemstoneWelcomeScreenNavBarRefresher$onWelcomeScreenChanged$1"`
- `.field public final synthetic A00:LX/0dz9;`
- `.method public constructor <init>(LX/0dz9;)V`
- `.method public final run()V`

### `smali_classes16/X/0eR9.smali`

- `.class public final LX/0eR9;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "GroupsViewRulesFragment$updateNavBarTitle$1"`
- `.field public final synthetic A00:Lcom/facebook/groups/rules/GroupsViewRulesFragment;`
- `.method public constructor <init>(Lcom/facebook/groups/rules/GroupsViewRulesFragment;)V`
- `.method public final run()V`

### `smali_classes16/X/0eSd.smali`

- `.class public final LX/0eSd;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "FbShortsReactionsTabBarSurfaceSpec$onRenderWithData$1"`
- `.field public final synthetic A00:LX/0eGP;`
- `.field public final synthetic A01:Lcom/google/common/collect/ImmutableList;`
- `.method public constructor <init>(LX/0eGP;Lcom/google/common/collect/ImmutableList;)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "FbShortsReactionsTabBarSurfaceSpec$onRenderWithData$1"`

### `smali_classes16/X/0eSs.smali`

- `.class public final LX/0eSs;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "GroupsMemberListSeeAllFragment$onCreateView$1$render$1$1$1"`
- `.field public final synthetic A00:Lcom/facebook/groups/memberlist/memberlistv2/GroupsMemberListSeeAllFragment;`
- `.field public final synthetic A01:LX/0BCc;`
- `.method public constructor <init>(Lcom/facebook/groups/memberlist/memberlistv2/GroupsMemberListSeeAllFragment;LX/0BCc;)V`
- `.method public final run()V`

### `smali_classes16/X/0eTH.smali`

- `.class public final LX/0eTH;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "NavigationBarController$updateSubNavBarPosition$1"`
- `.field public final synthetic A00:I`
- `.field public final synthetic A01:LX/02Le;`
- `.method public constructor <init>(LX/02Le;I)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "NavigationBarController$updateSubNavBarPosition$1"`

### `smali_classes16/X/0eU3.smali`

- `.class public final LX/0eU3;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "GroupsChatRoomNavigationBar$prefetchEntityMenuOnce$1$1"`
- `.field public final synthetic A00:Landroid/content/Context;`
- `.field public final synthetic A01:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public final synthetic A02:Ljava/lang/String;`
- `.method public constructor <init>(Lcom/facebook/auth/usersession/FbUserSession;Landroid/content/Context;Ljava/lang/String;)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "GroupsChatRoomNavigationBar$prefetchEntityMenuOnce$1$1"`

### `smali_classes16/com/facebook/fbshorts/feedback/reactions/ui/FbShortsReactionsTabBarDataFetch.smali`

- `.class public final Lcom/facebook/fbshorts/feedback/reactions/ui/FbShortsReactionsTabBarDataFetch;`
- `.field public A00:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public A01:Ljava/lang/String;`
- `.field public A02:Ljava/lang/String;`
- `.field public A03:LX/0dd4;`
- `.field public A04:LX/046C;`
- `.method public constructor <init>()V`
- `.method public static create(LX/046C;LX/0dd4;)Lcom/facebook/fbshorts/feedback/reactions/ui/FbShortsReactionsTabBarDataFetch;`
- `.method public final A02()LX/0Dlg;`
- Line 1: `.class public final Lcom/facebook/fbshorts/feedback/reactions/ui/FbShortsReactionsTabBarDataFetch;`
- Line 51: `.method public static create(LX/046C;LX/0dd4;)Lcom/facebook/fbshorts/feedback/reactions/ui/FbShortsReactionsTabBarDataFetch;`
- Line 54: `new-instance v1, Lcom/facebook/fbshorts/feedback/reactions/ui/FbShortsReactionsTabBarDataFetch;`
- Line 58: `iput-object p0, v1, Lcom/facebook/fbshorts/feedback/reactions/ui/FbShortsReactionsTabBarDataFetch;->A04:LX/046C;`
- Line 62: `iput-object v0, v1, Lcom/facebook/fbshorts/feedback/reactions/ui/FbShortsReactionsTabBarDataFetch;->A01:Ljava/lang/String;`
- Line 66: `iput-object v0, v1, Lcom/facebook/fbshorts/feedback/reactions/ui/FbShortsReactionsTabBarDataFetch;->A00:Lcom/facebook/auth/usersession/FbUserSession;`
- Line 70: `iput-object v0, v1, Lcom/facebook/fbshorts/feedback/reactions/ui/FbShortsReactionsTabBarDataFetch;->A02:Ljava/lang/String;`
- Line 72: `iput-object p1, v1, Lcom/facebook/fbshorts/feedback/reactions/ui/FbShortsReactionsTabBarDataFetch;->A03:LX/0dd4;`
- Line 82: `iget-object v5, p0, Lcom/facebook/fbshorts/feedback/reactions/ui/FbShortsReactionsTabBarDataFetch;->A04:LX/046C;`
- Line 84: `iget-object v2, p0, Lcom/facebook/fbshorts/feedback/reactions/ui/FbShortsReactionsTabBarDataFetch;->A00:Lcom/facebook/auth/usersession/FbUserSession;`
- Line 86: `iget-object v1, p0, Lcom/facebook/fbshorts/feedback/reactions/ui/FbShortsReactionsTabBarDataFetch;->A02:Ljava/lang/String;`
- Line 88: `iget-object v6, p0, Lcom/facebook/fbshorts/feedback/reactions/ui/FbShortsReactionsTabBarDataFetch;->A01:Ljava/lang/String;`

### `smali_classes17/X/0fNs.smali`

- `.class public LX/0fNs;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "ExpandingLegacyNavigationBar"`
- `.field public A00:LX/0fjD;`
- `.method public constructor <init>(Landroid/content/Context;)V`
- `.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;)V`
- `.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V`
- `.method public synthetic constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;IILkotlin/jvm/internal/DefaultConstructorMarker;)V`
- `.method public Lg5(Ljava/lang/CharSequence;)V`
- Line 7: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "ExpandingLegacyNavigationBar"`

### `smali_classes17/X/0fXg.smali`

- `.class public final LX/0fXg;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "ComposerPreviewCrossPostingDetailsFragment"`
- `.field public A00:LX/0hOU;`
- `.field public final A01:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public final A02:LX/00xe;`
- `.field public final A03:LX/00nI;`
- `.method public constructor <init>()V`
- `.method public final initNavBarConfig()V`
- `.method public final onBackPressed()Z`
- `.method public final onCreateView(Landroid/view/LayoutInflater;Landroid/view/ViewGroup;Landroid/os/Bundle;)Landroid/view/View;`
- `.method public final onViewCreated(Landroid/view/View;Landroid/os/Bundle;)V`
- `.method public final shouldInitializeNavBar()Z`
- Line 176: `check-cast v7, Lcom/facebook/navigation/navbar/NavigationBar;`
- Line 194: `invoke-virtual/range {v1 .. v8}, LX/02Le;->A0F(Landroid/view/View;Landroid/view/ViewStub;Landroid/view/ViewStub;Landroid/view/Window;Landroidx/fragment/app/Fragment;Lcom/facebook/navigation/navbar/NavigationBar;Z)V`

### `smali_classes17/X/0fY7.smali`

- `.class public final LX/0fY7;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "FundraiserCreationSuggestedCoverPhotoFragment"`
- `.field public A00:LX/0fQO;`
- `.field public A01:Lcom/facebook/socialgood/model/FundraiserCoverPhotoModel;`
- `.field public A02:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public A03:LX/036k;`
- `.field public final A04:LX/02H2;`
- `.method public constructor <init>()V`
- `.method public final initNavBarConfig()V`
- `.method public final onActivityResult(IILandroid/content/Intent;)V`
- `.method public final onCreateView(Landroid/view/LayoutInflater;Landroid/view/ViewGroup;Landroid/os/Bundle;)Landroid/view/View;`
- `.method public final onFragmentCreate(Landroid/os/Bundle;)V`
- `.method public final onSaveInstanceState(Landroid/os/Bundle;)V`
- `.method public final onStart()V`
- `.method public final onViewCreated(Landroid/view/View;Landroid/os/Bundle;)V`
- `.method public final shouldInitializeNavBar()Z`

### `smali_classes17/X/0fYF.smali`

- `.class public final LX/0fYF;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "LocalSplitScreenDeeplinkFragment"`
- `.field public A00:LX/118S;`
- `.field public A01:LX/02bq;`
- `.field public A02:Ljava/lang/String;`
- `.field public A03:Ljava/util/List;`
- `.method public constructor <init>()V`
- `.method public final Bhg()V`
- `.method public final KDz()V`
- `.method public final KE0()V`
- `.method public final LlP()Z`
- `.method public final initNavBarConfig()V`
- `.method public final onActivityResult(IILandroid/content/Intent;)V`
- `.method public final onAttach(Landroid/content/Context;)V`
- `.method public final onCreateView(Landroid/view/LayoutInflater;Landroid/view/ViewGroup;Landroid/os/Bundle;)Landroid/view/View;`
- `.method public final onDestroyView()V`
- `.method public final shouldInitializeNavBar()Z`

### `smali_classes17/X/0i4W.smali`

- `.class public final LX/0i4W;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "NavigationBarController$1"`
- `.field public final synthetic A00:LX/00Ul;`
- `.field public final synthetic A01:LX/02Le;`
- `.method public constructor <init>(LX/00Ul;LX/02Le;)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "NavigationBarController$1"`

### `smali_classes18/X/0lfc.smali`

- `.class public final LX/0lfc;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "StickersTabBarComponentSpec$onSelectedPageChangeTrigger$1"`
- `.field public final synthetic A00:I`
- `.field public final synthetic A01:LX/022j;`
- `.method public constructor <init>(LX/022j;I)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "StickersTabBarComponentSpec$onSelectedPageChangeTrigger$1"`

### `smali_classes18/X/0lga.smali`

- `.class public final LX/0lga;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "GroupsChatRoomNavigationBar$prefetchEntityMenuOnce$1"`
- `.field public final synthetic A00:Landroid/content/Context;`
- `.field public final synthetic A01:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public final synthetic A02:Ljava/lang/String;`
- `.method public constructor <init>(Lcom/facebook/auth/usersession/FbUserSession;Landroid/content/Context;Ljava/lang/String;)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "GroupsChatRoomNavigationBar$prefetchEntityMenuOnce$1"`

### `smali_classes18/com/facebook/messaginginblue/threadview/features/navigationbar/plugins/implementations/additionalprofilenavigationbar/AdditionalProfileNavigationBar.smali`

- `.class public final Lcom/facebook/messaginginblue/threadview/features/navigationbar/plugins/implementations/additionalprofilenavigationbar/AdditionalProfileNavigationBar;`
- `.field public final A00:Landroid/content/Context;`
- `.field public final A01:Lcom/facebook/ipc/freddie/messenger/logging/MibLoggerParams;`
- `.field public final A02:LX/01CA;`
- `.field public final A03:LX/01CA;`
- `.field public final A04:Lcom/facebook/messaging/model/threadkey/ThreadKey;`
- `.field public final A05:Lcom/facebook/auth/usersession/FbUserSession;`
- `.method public constructor <init>(Landroid/content/Context;Lcom/facebook/auth/usersession/FbUserSession;Lcom/facebook/ipc/freddie/messenger/logging/MibLoggerParams;Lcom/facebook/messaging/model/threadkey/ThreadKey;)V`
- Line 1: `.class public final Lcom/facebook/messaginginblue/threadview/features/navigationbar/plugins/implementations/additionalprofilenavigationbar/AdditionalProfileNavigationBar;`
- Line 28: `iput-object p2, p0, Lcom/facebook/messaginginblue/threadview/features/navigationbar/plugins/implementations/additionalprofilenavigationbar/AdditionalProfileNavigationBar;->A05:Lcom/facebook/auth/usersession/FbUserSession;`
- Line 30: `iput-object p1, p0, Lcom/facebook/messaginginblue/threadview/features/navigationbar/plugins/implementations/additionalprofilenavigationbar/AdditionalProfileNavigationBar;->A00:Landroid/content/Context;`
- Line 32: `iput-object p3, p0, Lcom/facebook/messaginginblue/threadview/features/navigationbar/plugins/implementations/additionalprofilenavigationbar/AdditionalProfileNavigationBar;->A01:Lcom/facebook/ipc/freddie/messenger/logging/MibLoggerParams;`
- Line 34: `iput-object p4, p0, Lcom/facebook/messaginginblue/threadview/features/navigationbar/plugins/implementations/additionalprofilenavigationbar/AdditionalProfileNavigationBar;->A04:Lcom/facebook/messaging/model/threadkey/ThreadKey;`
- Line 42: `iput-object v0, p0, Lcom/facebook/messaginginblue/threadview/features/navigationbar/plugins/implementations/additionalprofilenavigationbar/AdditionalProfileNavigationBar;->A02:LX/01CA;`
- Line 50: `iput-object v0, p0, Lcom/facebook/messaginginblue/threadview/features/navigationbar/plugins/implementations/additionalprofilenavigationbar/AdditionalProfileNavigationBar;->A03:LX/01CA;`

### `smali_classes18/com/facebook/messaginginblue/threadview/features/navigationbar/plugins/implementations/defaultplugin/DefaultNavigationBar.smali`

- `.class public abstract Lcom/facebook/messaginginblue/threadview/features/navigationbar/plugins/implementations/defaultplugin/DefaultNavigationBar;`
- `.method public static final A00(Lcom/facebook/auth/usersession/FbUserSession;LX/0GnO;LX/0Gk1;LX/0lCY;)V`
- Line 1: `.class public abstract Lcom/facebook/messaginginblue/threadview/features/navigationbar/plugins/implementations/defaultplugin/DefaultNavigationBar;`

### `smali_classes18/com/facebook/messaginginblue/threadview/features/navigationbar/plugins/implementations/gemstone/GemstoneThreadNavigationBar.smali`

- `.class public final Lcom/facebook/messaginginblue/threadview/features/navigationbar/plugins/implementations/gemstone/GemstoneThreadNavigationBar;`
- `.field public final A00:Landroid/content/Context;`
- `.field public final A01:LX/01CA;`
- `.field public final A02:LX/01CA;`
- `.field public final A03:LX/01CA;`
- `.field public final A04:Lcom/facebook/messaging/model/threadkey/ThreadKey;`
- `.field public final A05:Lcom/facebook/messaginginblue/common/plugins/context/PluginContext;`
- `.method public constructor <init>(Landroid/content/Context;Lcom/facebook/messaging/model/threadkey/ThreadKey;Lcom/facebook/messaginginblue/common/plugins/context/PluginContext;)V`
- Line 1: `.class public final Lcom/facebook/messaginginblue/threadview/features/navigationbar/plugins/implementations/gemstone/GemstoneThreadNavigationBar;`
- Line 28: `iput-object p1, p0, Lcom/facebook/messaginginblue/threadview/features/navigationbar/plugins/implementations/gemstone/GemstoneThreadNavigationBar;->A00:Landroid/content/Context;`
- Line 30: `iput-object p3, p0, Lcom/facebook/messaginginblue/threadview/features/navigationbar/plugins/implementations/gemstone/GemstoneThreadNavigationBar;->A05:Lcom/facebook/messaginginblue/common/plugins/context/PluginContext;`
- Line 32: `iput-object p2, p0, Lcom/facebook/messaginginblue/threadview/features/navigationbar/plugins/implementations/gemstone/GemstoneThreadNavigationBar;->A04:Lcom/facebook/messaging/model/threadkey/ThreadKey;`
- Line 40: `iput-object v0, p0, Lcom/facebook/messaginginblue/threadview/features/navigationbar/plugins/implementations/gemstone/GemstoneThreadNavigationBar;->A01:LX/01CA;`
- Line 48: `iput-object v0, p0, Lcom/facebook/messaginginblue/threadview/features/navigationbar/plugins/implementations/gemstone/GemstoneThreadNavigationBar;->A02:LX/01CA;`
- Line 56: `iput-object v0, p0, Lcom/facebook/messaginginblue/threadview/features/navigationbar/plugins/implementations/gemstone/GemstoneThreadNavigationBar;->A03:LX/01CA;`

### `smali_classes18/com/facebook/messaginginblue/threadview/features/navigationbar/plugins/implementations/groupschatroomnavigationbar/GroupsChatRoomNavigationBar.smali`

- `.class public abstract Lcom/facebook/messaginginblue/threadview/features/navigationbar/plugins/implementations/groupschatroomnavigationbar/GroupsChatRoomNavigationBar;`
- `.field public static final A00:LX/01CA;`
- `.field public static final A01:LX/01CA;`
- `.field public static final A02:LX/01CA;`
- `.method public static constructor <clinit>()V`
- `.method public static final A00(Landroid/content/Context;Lcom/facebook/auth/usersession/FbUserSession;LX/0Xae;LX/0m4o;Lcom/facebook/messaging/model/threadkey/ThreadKey;LX/0lRD;LX/0lCY;)LX/0S6k;`
- Line 1: `.class public abstract Lcom/facebook/messaginginblue/threadview/features/navigationbar/plugins/implementations/groupschatroomnavigationbar/GroupsChatRoomNavigationBar;`
- Line 24: `sput-object v0, Lcom/facebook/messaginginblue/threadview/features/navigationbar/plugins/implementations/groupschatroomnavigationbar/GroupsChatRoomNavigationBar;->A00:LX/01CA;`
- Line 32: `sput-object v0, Lcom/facebook/messaginginblue/threadview/features/navigationbar/plugins/implementations/groupschatroomnavigationbar/GroupsChatRoomNavigationBar;->A01:LX/01CA;`
- Line 38: `sput-object v0, Lcom/facebook/messaginginblue/threadview/features/navigationbar/plugins/implementations/groupschatroomnavigationbar/GroupsChatRoomNavigationBar;->A02:LX/01CA;`

### `smali_classes18/com/facebook/messaginginblue/threadview/features/navigationbar/plugins/implementations/marketplace/MarketplaceNavigationBar.smali`

- `.class public abstract Lcom/facebook/messaginginblue/threadview/features/navigationbar/plugins/implementations/marketplace/MarketplaceNavigationBar;`
- `.field public static final A00:Lcom/facebook/common/callercontext/CallerContext;`
- `.method public static constructor <clinit>()V`
- Line 1: `.class public abstract Lcom/facebook/messaginginblue/threadview/features/navigationbar/plugins/implementations/marketplace/MarketplaceNavigationBar;`
- Line 14: `const-string v0, "MarketplaceNavigationBar"`
- Line 20: `sput-object v0, Lcom/facebook/messaginginblue/threadview/features/navigationbar/plugins/implementations/marketplace/MarketplaceNavigationBar;->A00:Lcom/facebook/common/callercontext/CallerContext;`

### `smali_classes18/com/facebook/messaginginblue/threadview/features/navigationbar/plugins/implementations/publicchats/PublicChatsNavigationBar.smali`

- `.class public final Lcom/facebook/messaginginblue/threadview/features/navigationbar/plugins/implementations/publicchats/PublicChatsNavigationBar;`
- `.field public final A00:Landroid/content/Context;`
- `.field public final A01:LX/01CA;`
- `.field public final A02:Lcom/facebook/messaging/model/threadkey/ThreadKey;`
- `.field public final A03:Lcom/facebook/messaginginblue/publicchats/type/PublicChatsPluginContext;`
- `.field public final A04:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public final A05:Lcom/facebook/messaginginblue/common/plugins/context/PluginContext;`
- `.method public constructor <init>(Landroid/content/Context;Lcom/facebook/auth/usersession/FbUserSession;Lcom/facebook/messaging/model/threadkey/ThreadKey;Lcom/facebook/messaginginblue/common/plugins/context/PluginContext;)V`
- `.method public final A00(Lcom/facebook/auth/usersession/FbUserSession;LX/0lCY;)V`
- Line 1: `.class public final Lcom/facebook/messaginginblue/threadview/features/navigationbar/plugins/implementations/publicchats/PublicChatsNavigationBar;`
- Line 28: `iput-object p2, p0, Lcom/facebook/messaginginblue/threadview/features/navigationbar/plugins/implementations/publicchats/PublicChatsNavigationBar;->A04:Lcom/facebook/auth/usersession/FbUserSession;`
- Line 30: `iput-object p1, p0, Lcom/facebook/messaginginblue/threadview/features/navigationbar/plugins/implementations/publicchats/PublicChatsNavigationBar;->A00:Landroid/content/Context;`
- Line 32: `iput-object p3, p0, Lcom/facebook/messaginginblue/threadview/features/navigationbar/plugins/implementations/publicchats/PublicChatsNavigationBar;->A02:Lcom/facebook/messaging/model/threadkey/ThreadKey;`
- Line 34: `iput-object p4, p0, Lcom/facebook/messaginginblue/threadview/features/navigationbar/plugins/implementations/publicchats/PublicChatsNavigationBar;->A05:Lcom/facebook/messaginginblue/common/plugins/context/PluginContext;`
- Line 42: `iput-object v0, p0, Lcom/facebook/messaginginblue/threadview/features/navigationbar/plugins/implementations/publicchats/PublicChatsNavigationBar;->A01:LX/01CA;`
- Line 46: `iput-object p4, p0, Lcom/facebook/messaginginblue/threadview/features/navigationbar/plugins/implementations/publicchats/PublicChatsNavigationBar;->A03:Lcom/facebook/messaginginblue/publicchats/type/PublicChatsPluginContext;`
- Line 66: `iget-object v12, p0, Lcom/facebook/messaginginblue/threadview/features/navigationbar/plugins/implementations/publicchats/PublicChatsNavigationBar;->A00:Landroid/content/Context;`
- Line 72: `iget-object v0, p0, Lcom/facebook/messaginginblue/threadview/features/navigationbar/plugins/implementations/publicchats/PublicChatsNavigationBar;->A02:Lcom/facebook/messaging/model/threadkey/ThreadKey;`
- Line 82: `iget-object v2, p0, Lcom/facebook/messaginginblue/threadview/features/navigationbar/plugins/implementations/publicchats/PublicChatsNavigationBar;->A01:LX/01CA;`
- Line 90: `const-string v2, "PublicChatsNavigationBar"`

### `smali_classes18/com/facebook/mig/bottomsheet/style/MigBottomSheetStyle$NavigationBarTheme.smali`

- `.class public final Lcom/facebook/mig/bottomsheet/style/MigBottomSheetStyle$NavigationBarTheme;`
- `.field public static final DARK_THEME_VISIBILITY:I`
- `.field public static final INSTANCE:Lcom/facebook/mig/bottomsheet/style/MigBottomSheetStyle$NavigationBarTheme;`
- `.field public static final LIGHT_THEME_VISIBILITY:I`
- `.field public static final SYSTEM_UI_VISIBILITY_MAPPING:LX/0FlO;`
- `.method public static constructor <clinit>()V`
- `.method public constructor <init>()V`
- `.method public static final apply(Landroid/view/Window;Lcom/facebook/mig/scheme/interfaces/MigColorScheme;)V`
- Line 1: `.class public final Lcom/facebook/mig/bottomsheet/style/MigBottomSheetStyle$NavigationBarTheme;`
- Line 9: `.field public static final INSTANCE:Lcom/facebook/mig/bottomsheet/style/MigBottomSheetStyle$NavigationBarTheme;`
- Line 20: `new-instance v0, Lcom/facebook/mig/bottomsheet/style/MigBottomSheetStyle$NavigationBarTheme;`
- Line 22: `invoke-direct {v0}, Lcom/facebook/mig/bottomsheet/style/MigBottomSheetStyle$NavigationBarTheme;-><init>()V`
- Line 24: `sput-object v0, Lcom/facebook/mig/bottomsheet/style/MigBottomSheetStyle$NavigationBarTheme;->INSTANCE:Lcom/facebook/mig/bottomsheet/style/MigBottomSheetStyle$NavigationBarTheme;`
- Line 28: `sput v2, Lcom/facebook/mig/bottomsheet/style/MigBottomSheetStyle$NavigationBarTheme;->LIGHT_THEME_VISIBILITY:I`
- Line 48: `sput-object v0, Lcom/facebook/mig/bottomsheet/style/MigBottomSheetStyle$NavigationBarTheme;->SYSTEM_UI_VISIBILITY_MAPPING:LX/0FlO;`
- Line 66: `sget-object v0, Lcom/facebook/mig/bottomsheet/style/MigBottomSheetStyle$NavigationBarTheme;->SYSTEM_UI_VISIBILITY_MAPPING:LX/0FlO;`
- Line 84: `invoke-virtual {p0, v0}, Landroid/view/Window;->setNavigationBarColor(I)V`

### `smali_classes19/X/0pAy.smali`

- `.class public final LX/0pAy;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "WordmarkNavigationBar$dismissTyaNux$4"`
- `.field public final synthetic A00:LX/0Ba4;`
- `.method public constructor <init>(LX/0Ba4;)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "WordmarkNavigationBar$dismissTyaNux$4"`

### `smali_classes19/X/0pB3.smali`

- `.class public final LX/0pB3;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "NotificationsTabNavBar$addExtraButtonToNavBar$1$1$remainingMenu$1"`
- `.field public final synthetic A00:Lcom/facebook/fds/bottomsheet/FDSBottomSheet;`
- `.method public constructor <init>(Lcom/facebook/fds/bottomsheet/FDSBottomSheet;)V`
- `.method public final run()V`

### `smali_classes19/X/0pEz.smali`

- `.class public final LX/0pEz;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "TabBarController$checkPendingTabUpdates$hideShowRunnable$1"`
- `.field public final synthetic A00:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public final synthetic A01:LX/02NU;`
- `.method public constructor <init>(Lcom/facebook/auth/usersession/FbUserSession;LX/02NU;)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "TabBarController$checkPendingTabUpdates$hideShowRunnable$1"`

### `smali_classes19/X/0pF0.smali`

- `.class public final LX/0pF0;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "NavigationBar$setupFragmentLifecycleListenerToCleanupButtonJewel$1"`
- `.field public final synthetic A00:Landroidx/fragment/app/Fragment;`
- `.field public final synthetic A01:Lcom/facebook/navigation/navbar/NavigationBar;`
- `.method public constructor <init>(Landroidx/fragment/app/Fragment;Lcom/facebook/navigation/navbar/NavigationBar;)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "NavigationBar$setupFragmentLifecycleListenerToCleanupButtonJewel$1"`
- Line 16: `.field public final synthetic A01:Lcom/facebook/navigation/navbar/NavigationBar;`
- Line 20: `.method public constructor <init>(Landroidx/fragment/app/Fragment;Lcom/facebook/navigation/navbar/NavigationBar;)V`
- Line 23: `iput-object p2, p0, LX/0pF0;->A01:Lcom/facebook/navigation/navbar/NavigationBar;`
- Line 37: `iget-object v3, p0, LX/0pF0;->A01:Lcom/facebook/navigation/navbar/NavigationBar;`
- Line 41: `iget-object v0, v3, Lcom/facebook/navigation/navbar/NavigationBar;->A04:LX/00aF;`
- Line 61: `iput-object v1, v3, Lcom/facebook/navigation/navbar/NavigationBar;->A04:LX/00aF;`

### `smali_classes19/X/0pHM.smali`

- `.class public final LX/0pHM;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "NotificationsNavBarActionsHelper$markAllAsReadOnClickAction$2"`
- `.field public final synthetic A00:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public final synthetic A01:LX/0oaD;`
- `.field public final synthetic A02:LX/0DlF;`
- `.method public constructor <init>(Lcom/facebook/auth/usersession/FbUserSession;LX/0oaD;LX/0DlF;)V`
- `.method public final run()V`

### `smali_classes19/X/0pJ2.smali`

- `.class public final LX/0pJ2;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "NotificationsNavBarActionsHelper$performBloksAction$1"`
- `.field public final synthetic A00:Landroid/content/Context;`
- `.field public final synthetic A01:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public final synthetic A02:LX/07QA;`
- `.field public final synthetic A03:LX/0oaD;`
- `.method public constructor <init>(Landroid/content/Context;Lcom/facebook/auth/usersession/FbUserSession;LX/07QA;LX/0oaD;)V`
- `.method public final run()V`

### `smali_classes19/X/0pKG.smali`

- `.class public final LX/0pKG;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "TopicTagMiniFeedNavBarTitleComponent$render$1$confirmShown$1"`
- `.field public final synthetic A00:Landroid/view/View;`
- `.field public final synthetic A01:LX/0Ba4;`
- `.field public final synthetic A02:Ljava/lang/String;`
- `.field public final synthetic A03:Lkotlin/jvm/functions/Function0;`
- `.field public final synthetic A04:LX/00B6;`
- `.method public constructor <init>(Landroid/view/View;LX/0Ba4;Ljava/lang/String;Lkotlin/jvm/functions/Function0;LX/00B6;)V`
- `.method public final run()V`

### `smali_classes19/X/0pKw.smali`

- `.class public final LX/0pKw;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "TopicTagMiniFeedNavBarTitleComponent$render$1$pendingShow$1"`
- `.field public final synthetic A00:Landroid/view/View;`
- `.field public final synthetic A01:LX/0Ba4;`
- `.field public final synthetic A02:LX/01RB;`
- `.field public final synthetic A03:Ljava/lang/Runnable;`
- `.field public final synthetic A04:Lkotlin/jvm/functions/Function0;`
- `.field public final synthetic A05:LX/00B6;`
- `.method public constructor <init>(Landroid/view/View;LX/0Ba4;LX/01RB;Ljava/lang/Runnable;Lkotlin/jvm/functions/Function0;LX/00B6;)V`
- `.method public final run()V`

### `smali_classes19/com/facebook/navigation/tabbar/ui/tabcustomization/TabCustomizationSettingsActivity.smali`

- `.class public final Lcom/facebook/navigation/tabbar/ui/tabcustomization/TabCustomizationSettingsActivity;`
- `.field public static final A0P:Ljava/util/List;`
- `.field public static final A0Q:Lcom/facebook/common/callercontext/CallerContext;`
- `.field public A00:I`
- `.field public A01:I`
- `.field public A02:Landroid/preference/PreferenceScreen;`
- `.field public A03:Landroid/view/View;`
- `.field public A04:Landroid/view/View;`
- `.field public A05:Landroid/view/View;`
- `.field public A06:Landroid/view/View;`
- `.field public A07:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public A08:LX/0nsi;`
- `.field public final A09:LX/00xe;`
- `.field public final A0A:LX/00xe;`
- `.field public final A0B:LX/00xe;`
- `.field public final A0C:LX/00xe;`
- `.field public final A0D:LX/00xe;`
- `.field public final A0E:LX/00xe;`
- `.field public final A0F:Lcom/google/common/base/Optional;`
- `.field public final A0G:Ljava/util/HashMap;`
- `.field public final A0H:Ljava/util/List;`
- `.field public final A0I:Ljava/util/List;`
- `.field public final A0J:Ljava/util/List;`
- `.field public final A0K:Ljava/util/List;`
- Line 1: `.class public final Lcom/facebook/navigation/tabbar/ui/tabcustomization/TabCustomizationSettingsActivity;`
- Line 71: `const-class v4, Lcom/facebook/navigation/tabbar/ui/tabcustomization/TabCustomizationSettingsActivity;`
- Line 99: `sput-object v0, Lcom/facebook/navigation/tabbar/ui/tabcustomization/TabCustomizationSettingsActivity;->A0P:Ljava/util/List;`
- Line 105: `sput-object v0, Lcom/facebook/navigation/tabbar/ui/tabcustomization/TabCustomizationSettingsActivity;->A0Q:Lcom/facebook/common/callercontext/CallerContext;`
- Line 119: `iput-object v0, p0, Lcom/facebook/navigation/tabbar/ui/tabcustomization/TabCustomizationSettingsActivity;->A0K:Ljava/util/List;`
- Line 125: `iput-object v0, p0, Lcom/facebook/navigation/tabbar/ui/tabcustomization/TabCustomizationSettingsActivity;->A0I:Ljava/util/List;`
- Line 131: `iput-object v0, p0, Lcom/facebook/navigation/tabbar/ui/tabcustomization/TabCustomizationSettingsActivity;->A0H:Ljava/util/List;`
- Line 137: `iput-object v0, p0, Lcom/facebook/navigation/tabbar/ui/tabcustomization/TabCustomizationSettingsActivity;->A0J:Ljava/util/List;`
- Line 141: `iput v0, p0, Lcom/facebook/navigation/tabbar/ui/tabcustomization/TabCustomizationSettingsActivity;->A00:I`
- Line 147: `iput-object v0, p0, Lcom/facebook/navigation/tabbar/ui/tabcustomization/TabCustomizationSettingsActivity;->A0L:Ljava/util/List;`
- Line 153: `iput-object v0, p0, Lcom/facebook/navigation/tabbar/ui/tabcustomization/TabCustomizationSettingsActivity;->A0G:Ljava/util/HashMap;`
- Line 159: `iput-object v0, p0, Lcom/facebook/navigation/tabbar/ui/tabcustomization/TabCustomizationSettingsActivity;->A09:LX/00xe;`

### `smali_classes19/com/facebook/stories/viewer/activity/StoryViewerBlackNavBarActivity.smali`

- `.class public final Lcom/facebook/stories/viewer/activity/StoryViewerBlackNavBarActivity;`
- `.method public constructor <init>()V`

### `smali_classes19/com/facebook/stories/viewer/activity/StoryViewerDefaultNavBarActivity.smali`

- `.class public final Lcom/facebook/stories/viewer/activity/StoryViewerDefaultNavBarActivity;`
- `.method public constructor <init>()V`

### `smali_classes2/X/02GT.smali`

- `.class public final LX/02GT;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "WordmarkController$logoClickActionRunnable$1"`
- `.field public final synthetic A00:LX/02GR;`
- `.method public constructor <init>(LX/02GR;)V`
- `.method public final run()V`
- Line 51: `check-cast v3, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 53: `iget-object v0, v3, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A09:LX/02GN;`
- Line 73: `iget-object v0, v3, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A0T:Ljava/lang/Runnable;`
- Line 257: `check-cast v3, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 259: `iget-object v0, v3, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A09:LX/02GN;`
- Line 288: `iget-object v0, v3, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A09:LX/02GN;`

### `smali_classes2/X/02OK.smali`

- `.class public final LX/02OK;`
- `.field public static A0M:Ljava/lang/String; = null`
- `.field public static A0N:Z = false`
- `.field public static final A0O:Lcom/facebook/common/callercontext/CallerContext;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "TabbarAnimationManager"`
- `.field public A00:Landroid/content/Context;`
- `.field public A01:LX/08vt;`
- `.field public A02:Ljava/lang/ref/WeakReference;`
- `.field public A03:Z`
- `.field public final A04:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public final A05:LX/00xe;`
- `.field public final A06:LX/00xe;`
- `.field public final A07:LX/00xe;`
- `.field public final A08:LX/00xe;`
- `.field public final A09:LX/00xe;`
- `.field public final A0A:LX/00xe;`
- `.field public final A0B:LX/00xe;`
- `.field public final A0C:LX/00xe;`
- `.field public final A0D:LX/00xe;`
- `.field public final A0E:LX/00xd;`
- `.field public final A0F:Ljava/util/HashMap;`
- `.field public final A0G:Ljava/util/HashMap;`
- `.field public final A0H:Ljava/util/HashMap;`
- `.field public final A0I:Ljava/util/HashMap;`
- Line 16: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "TabbarAnimationManager"`
- Line 315: `check-cast v0, Lcom/facebook/navigation/tabbar/state/model/TabTag;`
- Line 317: `iget-wide v0, v0, Lcom/facebook/navigation/tabbar/state/model/TabTag;->A03:J`
- Line 327: `const-string/jumbo v0, "null cannot be cast to non-null type com.facebook.navigation.tabbar.ui.TabOverlayView"`
- Line 371: `check-cast v0, Lcom/facebook/navigation/tabbar/state/model/TabTag;`
- Line 375: `iget-wide v0, v0, Lcom/facebook/navigation/tabbar/state/model/TabTag;->A03:J`

### `smali_classes2/X/02Oe.smali`

- `.class public final LX/02Oe;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "TabBarController$registerPreloadable$runnable$1"`
- `.field public final synthetic A00:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public final synthetic A01:LX/02NU;`
- `.field public final synthetic A02:Lcom/facebook/navigation/tabbar/state/model/TabTag;`
- `.method public constructor <init>(Lcom/facebook/auth/usersession/FbUserSession;LX/02NU;Lcom/facebook/navigation/tabbar/state/model/TabTag;)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "TabBarController$registerPreloadable$runnable$1"`
- Line 18: `.field public final synthetic A02:Lcom/facebook/navigation/tabbar/state/model/TabTag;`
- Line 22: `.method public constructor <init>(Lcom/facebook/auth/usersession/FbUserSession;LX/02NU;Lcom/facebook/navigation/tabbar/state/model/TabTag;)V`
- Line 27: `iput-object p3, p0, LX/02Oe;->A02:Lcom/facebook/navigation/tabbar/state/model/TabTag;`
- Line 43: `iget-object v5, p0, LX/02Oe;->A02:Lcom/facebook/navigation/tabbar/state/model/TabTag;`
- Line 47: `const-string v1, "TabBarController.getPreloadableFromTabTag"`
- Line 81: `invoke-interface {v0, v3, v5}, LX/03W6;->Iwa(Lcom/facebook/auth/usersession/FbUserSession;Lcom/facebook/navigation/tabbar/state/model/TabTag;)Z`
- Line 99: `invoke-virtual {v5}, Lcom/facebook/navigation/tabbar/state/model/TabTag;->A06()LX/0D8c;`

### `smali_classes2/X/02Pm.smali`

- `.class public final LX/02Pm;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "TabBarController$getTabOnDoubleTapAction$1"`
- `.field public final synthetic A00:LX/02NU;`
- `.method public constructor <init>(LX/02NU;)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "TabBarController$getTabOnDoubleTapAction$1"`

### `smali_classes2/X/02RG.smali`

- `.class public LX/02RG;`
- `.field public static final A0a:Lcom/facebook/common/callercontext/CallerContext;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "LegacyNavigationBar"`
- `.field public A00:I`
- `.field public A01:I`
- `.field public A02:I`
- `.field public A03:I`
- `.field public A04:Landroid/view/View$OnClickListener;`
- `.field public A05:Landroid/view/View;`
- `.field public A06:Landroid/widget/ImageView;`
- `.field public A07:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public A08:LX/02GN;`
- `.field public A09:LX/0C07;`
- `.field public A0A:LX/0PEn;`
- `.field public A0B:LX/0C03;`
- `.field public A0C:LX/0C03;`
- `.field public A0D:LX/0C03;`
- `.field public A0E:LX/02RA;`
- `.field public A0F:Ljava/lang/Runnable;`
- `.field public A0G:Z`
- `.field public A0H:Z`
- `.field public A0I:Z`
- `.field public A0J:Z`
- `.field public A0K:Z`
- Line 20: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "LegacyNavigationBar"`
- Line 708: `const-string v1, "LegacyNavigationBar.inflateDivider"`
- Line 2501: `const-string v1, "LegacyNavigationBar.setBottomDividerVisibility"`

### `smali_classes2/X/02RQ.smali`

- `.class public final LX/02RQ;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "LegacyNavigationBarController$setupMessengerButton$1"`
- `.field public final synthetic A00:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public final synthetic A01:LX/02Nu;`
- `.method public constructor <init>(Lcom/facebook/auth/usersession/FbUserSession;LX/02Nu;)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "LegacyNavigationBarController$setupMessengerButton$1"`
- Line 39: `const-string v1, "LegacyNavigationBarController.<get-titleBarButtonSpec>"`

### `smali_classes2/X/02S0.smali`

- `.class public final LX/02S0;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "TabBarController$checkForNuxesAsync$nuxChecks$1"`
- `.field public final synthetic A00:LX/02NU;`
- `.field public final synthetic A01:Lcom/facebook/navigation/tabbar/state/model/TabTag;`
- `.field public final synthetic A02:LX/02PM;`
- `.method public constructor <init>(LX/02NU;Lcom/facebook/navigation/tabbar/state/model/TabTag;LX/02PM;)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "TabBarController$checkForNuxesAsync$nuxChecks$1"`
- Line 16: `.field public final synthetic A01:Lcom/facebook/navigation/tabbar/state/model/TabTag;`
- Line 22: `.method public constructor <init>(LX/02NU;Lcom/facebook/navigation/tabbar/state/model/TabTag;LX/02PM;)V`
- Line 27: `iput-object p2, p0, LX/02S0;->A01:Lcom/facebook/navigation/tabbar/state/model/TabTag;`
- Line 43: `iget-object v0, p0, LX/02S0;->A01:Lcom/facebook/navigation/tabbar/state/model/TabTag;`
- Line 45: `iget-wide v3, v0, Lcom/facebook/navigation/tabbar/state/model/TabTag;->A03:J`

### `smali_classes2/X/02SC.smali`

- `.class public final LX/02SC;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "LegacyNavigationBarController$setupMessengerButton$1$1"`
- `.field public final synthetic A00:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public final synthetic A01:LX/02Nu;`
- `.field public final synthetic A02:Lcom/facebook/widget/titlebar/TitleBarButtonSpec;`
- `.method public constructor <init>(Lcom/facebook/auth/usersession/FbUserSession;LX/02Nu;Lcom/facebook/widget/titlebar/TitleBarButtonSpec;)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "LegacyNavigationBarController$setupMessengerButton$1$1"`
- Line 45: `const-string v1, "LegacyNavigationBarController.setupMessengerButton"`

### `smali_classes2/X/02Ym.smali`

- `.class public final LX/02Ym;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "WordmarkNavigationBar$configureForGlobalSearch$1"`
- `.field public final synthetic A00:Landroid/content/Context;`
- `.field public final synthetic A01:Landroid/os/Handler;`
- `.field public final synthetic A02:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- `.field public final synthetic A03:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- `.field public final synthetic A04:Ljava/lang/Integer;`
- `.method public constructor <init>(Landroid/content/Context;Landroid/os/Handler;Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;Ljava/lang/Integer;)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "WordmarkNavigationBar$configureForGlobalSearch$1"`
- Line 18: `.field public final synthetic A02:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 20: `.field public final synthetic A03:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 26: `.method public constructor <init>(Landroid/content/Context;Landroid/os/Handler;Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;Ljava/lang/Integer;)V`
- Line 31: `iput-object p3, p0, LX/02Ym;->A03:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 37: `iput-object p4, p0, LX/02Ym;->A02:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 57: `iget-object v0, p0, LX/02Ym;->A03:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 83: `iget-object v1, p0, LX/02Ym;->A02:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 87: `invoke-direct {v0, v1, v2, v4}, LX/02Yq;-><init>(Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;Ljava/lang/Integer;Ljava/lang/String;)V`

### `smali_classes2/X/02Yq.smali`

- `.class public final LX/02Yq;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "WordmarkNavigationBar$configureForGlobalSearch$1$1"`
- `.field public final synthetic A00:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- `.field public final synthetic A01:Ljava/lang/Integer;`
- `.field public final synthetic A02:Ljava/lang/String;`
- `.method public constructor <init>(Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;Ljava/lang/Integer;Ljava/lang/String;)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "WordmarkNavigationBar$configureForGlobalSearch$1$1"`
- Line 14: `.field public final synthetic A00:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 22: `.method public constructor <init>(Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;Ljava/lang/Integer;Ljava/lang/String;)V`
- Line 29: `iput-object p1, p0, LX/02Yq;->A00:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 45: `iget-object v1, p0, LX/02Yq;->A00:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`

### `smali_classes2/X/02Zp.smali`

- `.class public final LX/02Zp;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "WordmarkNavigationBar$onAttachedToWindow$preDrawRunnable$1"`
- `.field public final synthetic A00:LX/00xe;`
- `.field public final synthetic A01:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- `.method public constructor <init>(LX/00xe;Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "WordmarkNavigationBar$onAttachedToWindow$preDrawRunnable$1"`
- Line 16: `.field public final synthetic A01:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 20: `.method public constructor <init>(LX/00xe;Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;)V`
- Line 23: `iput-object p2, p0, LX/02Zp;->A01:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 37: `iget-object v1, p0, LX/02Zp;->A01:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 41: `invoke-static {v1, v0, v0}, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A0U(Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;ZZ)V`

### `smali_classes2/X/02Zq.smali`

- `.class public final LX/02Zq;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "WordmarkNavigationBar$scheduleTyaNuxAfterHierarchyUpdate$retryRunnable$1"`
- `.field public final synthetic A00:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- `.method public constructor <init>(Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "WordmarkNavigationBar$scheduleTyaNuxAfterHierarchyUpdate$retryRunnable$1"`
- Line 14: `.field public final synthetic A00:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 18: `.method public constructor <init>(Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;)V`
- Line 21: `iput-object p1, p0, LX/02Zq;->A00:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 33: `iget-object v2, p0, LX/02Zq;->A00:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 35: `sget-object v0, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A1Y:LX/01Fs;`
- Line 37: `iget-object v0, v2, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A0U:Ljava/lang/Runnable;`
- Line 43: `iput-object v0, v2, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A0U:Ljava/lang/Runnable;`
- Line 51: `iget-boolean v0, v2, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A0e:Z`
- Line 71: `invoke-static {v2}, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A0P(Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;)V`

### `smali_classes2/X/02jw.smali`

- `.class public final LX/02jw;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "WordmarkNavigationBar$setPrimaryButton$buttonDrawableRunnable$1"`
- `.field public final synthetic A00:I`
- `.field public final synthetic A01:Landroid/content/Context;`
- `.field public final synthetic A02:Landroid/os/Handler;`
- `.field public final synthetic A03:LX/04tK;`
- `.field public final synthetic A04:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- `.method public constructor <init>(Landroid/content/Context;Landroid/os/Handler;LX/04tK;Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;I)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "WordmarkNavigationBar$setPrimaryButton$buttonDrawableRunnable$1"`
- Line 22: `.field public final synthetic A04:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 26: `.method public constructor <init>(Landroid/content/Context;Landroid/os/Handler;LX/04tK;Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;I)V`
- Line 31: `iput-object p4, p0, LX/02jw;->A04:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 51: `sget-object v0, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A1X:LX/02Al;`
- Line 57: `iget-object v0, p0, LX/02jw;->A04:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 59: `iget-object v0, v0, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A10:LX/00xe;`

### `smali_classes2/X/02kE.smali`

- `.class public final LX/02kE;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "WordmarkNavigationBar$setPrimaryButton$buttonDrawableRunnable$1$1"`
- `.field public final synthetic A00:Landroid/graphics/drawable/Drawable;`
- `.field public final synthetic A01:LX/04tK;`
- `.method public constructor <init>(Landroid/graphics/drawable/Drawable;LX/04tK;)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "WordmarkNavigationBar$setPrimaryButton$buttonDrawableRunnable$1$1"`

### `smali_classes2/X/03EI.smali`

- `.class public final LX/03EI;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "TabBarController$clickTab$logReselect$1"`
- `.field public final synthetic A00:I`
- `.field public final synthetic A01:LX/02NU;`
- `.field public final synthetic A02:Lcom/facebook/navigation/tabbar/state/model/TabTag;`
- `.method public constructor <init>(LX/02NU;Lcom/facebook/navigation/tabbar/state/model/TabTag;I)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "TabBarController$clickTab$logReselect$1"`
- Line 18: `.field public final synthetic A02:Lcom/facebook/navigation/tabbar/state/model/TabTag;`
- Line 22: `.method public constructor <init>(LX/02NU;Lcom/facebook/navigation/tabbar/state/model/TabTag;I)V`
- Line 27: `iput-object p2, p0, LX/03EI;->A02:Lcom/facebook/navigation/tabbar/state/model/TabTag;`
- Line 55: `iget-object v7, p0, LX/03EI;->A02:Lcom/facebook/navigation/tabbar/state/model/TabTag;`
- Line 59: `invoke-virtual {v7}, Lcom/facebook/navigation/tabbar/state/model/TabTag;->A05()LX/01Yq;`
- Line 69: `iget-wide v0, v7, Lcom/facebook/navigation/tabbar/state/model/TabTag;->A03:J`
- Line 139: `const-string/jumbo v0, "tab_bar_reselect"`
- Line 167: `invoke-direct/range {v3 .. v10}, LX/06wO;-><init>(LX/029z;Lcom/facebook/auth/usersession/FbUserSession;LX/03kv;Lcom/facebook/navigation/tabbar/state/model/TabTag;LX/01Yq;Ljava/util/List;I)V`

### `smali_classes2/X/03O9.smali`

- `.class public final LX/03O9;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "WordmarkNavigationBar$observeCreationReplacement$listener$1"`
- `.field public final synthetic A00:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public final synthetic A01:LX/02jx;`
- `.field public final synthetic A02:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- `.method public constructor <init>(Lcom/facebook/auth/usersession/FbUserSession;LX/02jx;Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "WordmarkNavigationBar$observeCreationReplacement$listener$1"`
- Line 18: `.field public final synthetic A02:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 22: `.method public constructor <init>(Lcom/facebook/auth/usersession/FbUserSession;LX/02jx;Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;)V`
- Line 27: `iput-object p3, p0, LX/03O9;->A02:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 43: `iget-object v2, p0, LX/03O9;->A02:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 45: `sget-object v0, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A1Y:LX/01Fs;`
- Line 47: `invoke-static {v2}, LX/039a;->A0D(Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;)Lcom/facebook/auth/usersession/FbUserSession;`
- Line 55: `iget-object v0, v2, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A0I:LX/02jx;`
- Line 69: `iget-object v1, v2, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A1L:Ljava/lang/Object;`
- Line 74: `iget v0, v2, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A03:I`
- Line 78: `iput v0, v2, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A03:I`
- Line 94: `invoke-static {v2}, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A0R(Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;)V`

### `smali_classes2/com/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar.smali`

- `.class public final Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- `.field public static final A1W:Lcom/facebook/common/callercontext/CallerContext;`
- `.field public static final A1X:LX/02Al;`
- `.field public static final A1Y:LX/01Fs;`
- `.field public static final A1Z:Landroid/view/ViewGroup$MarginLayoutParams;`
- `.field public static final A1a:Ljava/util/concurrent/atomic/AtomicBoolean;`
- `.field public A00:F`
- `.field public A01:F`
- `.field public A02:I`
- `.field public A03:I`
- `.field public A04:Landroid/view/View;`
- `.field public A05:Landroid/view/View;`
- `.field public A06:Landroid/widget/ImageView;`
- `.field public A07:Landroid/widget/LinearLayout;`
- `.field public A08:LX/04tU;`
- `.field public A09:LX/02GN;`
- `.field public A0A:LX/0Ba4;`
- `.field public A0B:LX/0oIG;`
- `.field public A0C:LX/04tK;`
- `.field public A0D:Lcom/facebook/litho/LithoView;`
- `.field public A0E:LX/0vqF;`
- `.field public A0F:LX/05jc;`
- `.field public A0G:Lcom/facebook/navigation/navbar/NavigationBar;`
- `.field public A0H:LX/049Q;`
- Line 1: `.class public final Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 57: `.field public A0G:Lcom/facebook/navigation/navbar/NavigationBar;`
- Line 222: `sput-object v0, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A1a:Ljava/util/concurrent/atomic/AtomicBoolean;`
- Line 232: `sput-object v0, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A1Y:LX/01Fs;`
- Line 236: `sput-object v0, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A1X:LX/02Al;`
- Line 238: `const-string v0, "WordmarkNavigationBar"`
- Line 244: `sput-object v0, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A1W:Lcom/facebook/common/callercontext/CallerContext;`
- Line 254: `sput-object v0, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A1Z:Landroid/view/ViewGroup$MarginLayoutParams;`
- Line 276: `iput-object v0, p0, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A1R:LX/00xe;`
- Line 284: `iput-object v0, p0, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A0w:LX/00xe;`
- Line 296: `iput-object v0, p0, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A1G:LX/00xe;`
- Line 308: `iput-object v0, p0, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A1H:LX/00xe;`

### `smali_classes2/com/facebook/navigation/tabbar/state/model/NavigationConfig.smali`

- `.class public final Lcom/facebook/navigation/tabbar/state/model/NavigationConfig;`
- `.field public static final CREATOR:Landroid/os/Parcelable$Creator;`
- `.field public final A00:I`
- `.field public final A01:Lcom/google/common/collect/ImmutableList;`
- `.method public static constructor <clinit>()V`
- `.method public constructor <init>(Landroid/os/Parcel;)V`
- `.method public constructor <init>(Lcom/google/common/collect/ImmutableList;ZZ)V`
- `.method public static synthetic isLayoutDirectionRTL$annotations()V`
- `.method public final describeContents()I`
- `.method public final equals(Ljava/lang/Object;)Z`
- `.method public final hashCode()I`
- `.method public final writeToParcel(Landroid/os/Parcel;I)V`
- Line 1: `.class public final Lcom/facebook/navigation/tabbar/state/model/NavigationConfig;`
- Line 29: `sput-object v0, Lcom/facebook/navigation/tabbar/state/model/NavigationConfig;->CREATOR:Landroid/os/Parcelable$Creator;`
- Line 54: `const-class v0, Lcom/facebook/navigation/tabbar/state/model/TabTag;`
- Line 79: `iput-object v0, p0, Lcom/facebook/navigation/tabbar/state/model/NavigationConfig;->A01:Lcom/google/common/collect/ImmutableList;`
- Line 91: `iput v0, p0, Lcom/facebook/navigation/tabbar/state/model/NavigationConfig;->A00:I`
- Line 116: `iput-object p1, p0, Lcom/facebook/navigation/tabbar/state/model/NavigationConfig;->A01:Lcom/google/common/collect/ImmutableList;`
- Line 118: `iput v0, p0, Lcom/facebook/navigation/tabbar/state/model/NavigationConfig;->A00:I`
- Line 142: `instance-of v0, p1, Lcom/facebook/navigation/tabbar/state/model/NavigationConfig;`
- Line 148: `iget-object v1, p0, Lcom/facebook/navigation/tabbar/state/model/NavigationConfig;->A01:Lcom/google/common/collect/ImmutableList;`
- Line 150: `check-cast p1, Lcom/facebook/navigation/tabbar/state/model/NavigationConfig;`
- Line 152: `iget-object v0, p1, Lcom/facebook/navigation/tabbar/state/model/NavigationConfig;->A01:Lcom/google/common/collect/ImmutableList;`
- Line 160: `iget v1, p0, Lcom/facebook/navigation/tabbar/state/model/NavigationConfig;->A00:I`

### `smali_classes2/com/facebook/navigation/tabbar/state/model/TabTag.smali`

- `.class public abstract Lcom/facebook/navigation/tabbar/state/model/TabTag;`
- `.field public final A00:I`
- `.field public final A01:I`
- `.field public final A02:I`
- `.field public final A03:J`
- `.field public final A04:Ljava/lang/String;`
- `.field public final A05:Ljava/lang/String;`
- `.field public final A06:Ljava/lang/String;`
- `.field public final A07:Z`
- `.field public final A08:I`
- `.field public final A09:I`
- `.field public final A0A:Ljava/lang/String;`
- `.field public final A0B:Ljava/util/List;`
- `.method public constructor <init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;IIIIIJZ)V`
- `.method public A00()I`
- `.method public A01()I`
- `.method public A02()I`
- `.method public A03()I`
- `.method public A04()LX/01ZD;`
- `.method public A05()LX/01Yq;`
- `.method public A06()LX/0D8c;`
- `.method public A07()Ljava/lang/String;`
- `.method public final A08()Ljava/util/List;`
- `.method public A09(Lcom/facebook/auth/usersession/FbUserSession;Landroid/content/Intent;)V`
- Line 1: `.class public abstract Lcom/facebook/navigation/tabbar/state/model/TabTag;`
- Line 45: `iput-object p1, p0, Lcom/facebook/navigation/tabbar/state/model/TabTag;->A05:Ljava/lang/String;`
- Line 47: `iput p5, p0, Lcom/facebook/navigation/tabbar/state/model/TabTag;->A00:I`
- Line 49: `iput-boolean p12, p0, Lcom/facebook/navigation/tabbar/state/model/TabTag;->A07:Z`
- Line 51: `iput-object p2, p0, Lcom/facebook/navigation/tabbar/state/model/TabTag;->A04:Ljava/lang/String;`
- Line 53: `iput p6, p0, Lcom/facebook/navigation/tabbar/state/model/TabTag;->A01:I`
- Line 55: `iput p7, p0, Lcom/facebook/navigation/tabbar/state/model/TabTag;->A09:I`
- Line 57: `iput-object p3, p0, Lcom/facebook/navigation/tabbar/state/model/TabTag;->A06:Ljava/lang/String;`
- Line 59: `iput-object p4, p0, Lcom/facebook/navigation/tabbar/state/model/TabTag;->A0A:Ljava/lang/String;`
- Line 61: `iput p8, p0, Lcom/facebook/navigation/tabbar/state/model/TabTag;->A08:I`
- Line 63: `iput p9, p0, Lcom/facebook/navigation/tabbar/state/model/TabTag;->A02:I`
- Line 65: `iput-wide p10, p0, Lcom/facebook/navigation/tabbar/state/model/TabTag;->A03:J`

### `smali_classes2/com/facebook/navigation/tabbar/ui/TabBarContainerLayout.smali`

- `.class public final Lcom/facebook/navigation/tabbar/ui/TabBarContainerLayout;`
- `.field public A00:I`
- `.field public A01:Landroid/graphics/Paint;`
- `.field public A02:Landroid/graphics/Path;`
- `.field public A03:Landroid/graphics/Point;`
- `.field public A04:LX/02FT;`
- `.field public A05:LX/03HL;`
- `.field public A06:Ljava/lang/Integer;`
- `.field public A07:Z`
- `.field public A08:Z`
- `.field public A09:Z`
- `.field public A0A:Z`
- `.field public final A0B:Landroid/graphics/Paint;`
- `.field public final A0C:LX/00xe;`
- `.field public final A0D:LX/00xe;`
- `.field public final A0E:LX/00xe;`
- `.field public final A0F:[F`
- `.method public constructor <init>(Landroid/content/Context;)V`
- `.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;)V`
- `.method public synthetic constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;ILkotlin/jvm/internal/DefaultConstructorMarker;)V`
- `.method private final A00(I)Landroid/graphics/Point;`
- `.method private final A01(Landroid/graphics/Canvas;Z)V`
- `.method public final Go6(I)I`
- `.method public final Kkf(LX/02dW;FI)V`
- Line 1: `.class public final Lcom/facebook/navigation/tabbar/ui/TabBarContainerLayout;`
- Line 54: `invoke-direct {p0, p1, v0}, Lcom/facebook/navigation/tabbar/ui/TabBarContainerLayout;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V`
- Line 84: `iput-object v0, p0, Lcom/facebook/navigation/tabbar/ui/TabBarContainerLayout;->A0D:LX/00xe;`
- Line 101: `iput-object v0, p0, Lcom/facebook/navigation/tabbar/ui/TabBarContainerLayout;->A0E:LX/00xe;`
- Line 118: `iput-object v0, p0, Lcom/facebook/navigation/tabbar/ui/TabBarContainerLayout;->A0C:LX/00xe;`
- Line 130: `iput-object v0, p0, Lcom/facebook/navigation/tabbar/ui/TabBarContainerLayout;->A0F:[F`
- Line 143: `iput-object v0, p0, Lcom/facebook/navigation/tabbar/ui/TabBarContainerLayout;->A05:LX/03HL;`
- Line 150: `iput-boolean v0, p0, Lcom/facebook/navigation/tabbar/ui/TabBarContainerLayout;->A07:Z`
- Line 188: `iput-object v2, p0, Lcom/facebook/navigation/tabbar/ui/TabBarContainerLayout;->A0B:Landroid/graphics/Paint;`
- Line 211: `invoke-direct {p0, p1, p2}, Lcom/facebook/navigation/tabbar/ui/TabBarContainerLayout;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V`
- Line 222: `invoke-virtual {p0, p1}, Lcom/facebook/navigation/tabbar/ui/TabBarContainerLayout;->Go6(I)I`
- Line 305: `iget-object v11, v8, Lcom/facebook/navigation/tabbar/ui/TabBarContainerLayout;->A02:Landroid/graphics/Path;`

### `smali_classes20/X/0sdu.smali`

- `.class public final LX/0sdu;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "ProdashProductNameVariantCache$set$1"`
- `.method public constructor <init>()V`
- `.method public final run()V`

### `smali_classes20/X/0seK.smali`

- `.class public final LX/0seK;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "FMSplitScreenNavBarController$setup$runnable$1"`
- `.field public final synthetic A00:Landroid/app/Activity;`
- `.method public constructor <init>(Landroid/app/Activity;)V`
- `.method public final run()V`
- Line 67: `invoke-static {}, Landroid/view/WindowInsets$Type;->navigationBars()I`

### `smali_classes20/X/0sgn.smali`

- `.class public final LX/0sgn;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "TabBarViewPager$setCurrentItem$1"`
- `.field public final synthetic A00:Landroid/view/View;`
- `.method public constructor <init>(Landroid/view/View;)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "TabBarViewPager$setCurrentItem$1"`

### `smali_classes20/X/0sjm.smali`

- `.class public final LX/0sjm;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "FBReactBottomSheetManager$Companion$calculateNavigationBarHeight$1"`
- `.field public final synthetic A00:Landroid/view/View;`
- `.field public final synthetic A01:LX/03S4;`
- `.method public constructor <init>(Landroid/view/View;LX/03S4;)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "FBReactBottomSheetManager$Companion$calculateNavigationBarHeight$1"`

### `smali_classes20/X/0snI.smali`

- `.class public final LX/0snI;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "FeedsPillTabBarController$setRootAndSizeSpec$1"`
- `.field public final synthetic A00:LX/01CA;`
- `.field public final synthetic A01:LX/01Hf;`
- `.field public final synthetic A02:Lcom/facebook/litho/ComponentTree;`
- `.method public constructor <init>(LX/01CA;LX/01Hf;Lcom/facebook/litho/ComponentTree;)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "FeedsPillTabBarController$setRootAndSizeSpec$1"`

### `smali_classes20/X/0sno.smali`

- `.class public final LX/0sno;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "TabbarAnimationManager$SparkleRunnable"`
- `.field public final A00:J`
- `.field public final A01:I`
- `.field public final synthetic A02:LX/02OK;`
- `.method public constructor <init>(LX/02OK;IJ)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "TabbarAnimationManager$SparkleRunnable"`
- Line 154: `const-string v0, "tab_bar"`

### `smali_classes20/X/0snp.smali`

- `.class public final LX/0snp;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "ExploreSurfaceFragmentContainerController$setFragmentContainerTopMargin$1"`
- `.field public final synthetic A00:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public final synthetic A01:LX/0sUM;`
- `.field public final synthetic A02:LX/0rBs;`
- `.method public constructor <init>(Lcom/facebook/auth/usersession/FbUserSession;LX/0sUM;LX/0rBs;)V`
- `.method public final run()V`
- Line 51: `iget-object v0, v0, LX/01Jo;->A01:Lcom/facebook/navigation/tabbar/state/model/TabTag;`
- Line 55: `iget-wide v6, v0, Lcom/facebook/navigation/tabbar/state/model/TabTag;->A03:J`

### `smali_classes20/X/0spS.smali`

- `.class public final LX/0spS;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "NavigationBarController$updateNavBarConfig$1"`
- `.field public final synthetic A00:Landroidx/fragment/app/Fragment;`
- `.field public final synthetic A01:Lcom/facebook/navigation/navbar/NavigationBar;`
- `.field public final synthetic A02:LX/02Le;`
- `.field public final synthetic A03:LX/049S;`
- `.method public constructor <init>(Landroidx/fragment/app/Fragment;Lcom/facebook/navigation/navbar/NavigationBar;LX/02Le;LX/049S;)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "NavigationBarController$updateNavBarConfig$1"`
- Line 16: `.field public final synthetic A01:Lcom/facebook/navigation/navbar/NavigationBar;`
- Line 24: `.method public constructor <init>(Landroidx/fragment/app/Fragment;Lcom/facebook/navigation/navbar/NavigationBar;LX/02Le;LX/049S;)V`
- Line 27: `iput-object p2, p0, LX/0spS;->A01:Lcom/facebook/navigation/navbar/NavigationBar;`
- Line 45: `iget-object v3, p0, LX/0spS;->A01:Lcom/facebook/navigation/navbar/NavigationBar;`
- Line 55: `invoke-virtual {v3, v1, v2, v0}, Lcom/facebook/navigation/navbar/NavigationBar;->A0L(Landroidx/fragment/app/Fragment;LX/049S;Ljava/lang/Runnable;)V`

### `smali_classes20/X/0spT.smali`

- `.class public final LX/0spT;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "TabBarViewPager$setCurrentItem$2"`
- `.field public final synthetic A00:I`
- `.field public final synthetic A01:LX/02E0;`
- `.field public final synthetic A02:Lkotlin/jvm/functions/Function0;`
- `.field public final synthetic A03:Z`
- `.method public constructor <init>(LX/02E0;Lkotlin/jvm/functions/Function0;IZ)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "TabBarViewPager$setCurrentItem$2"`

### `smali_classes21/X/0tX1.smali`

- `.class public final LX/0tX1;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "SecurityCheckupPasswordChangeFragment"`
- `.field public A00:Landroid/widget/ProgressBar;`
- `.field public A01:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public A02:LX/04xe;`
- `.field public A03:LX/02vP;`
- `.field public A04:LX/0Jy8;`
- `.field public A05:LX/0tWp;`
- `.field public A06:Ljava/util/concurrent/ExecutorService;`
- `.method public constructor <init>()V`
- `.method public final BhC()V`
- `.method public final Bog()V`
- `.method public final initNavBarConfig()V`
- `.method public final onActivityCreated(Landroid/os/Bundle;)V`
- `.method public final onAttach(Landroid/content/Context;)V`
- `.method public final onCreateView(Landroid/view/LayoutInflater;Landroid/view/ViewGroup;Landroid/os/Bundle;)Landroid/view/View;`
- `.method public final onFragmentCreate(Landroid/os/Bundle;)V`
- `.method public final onStart()V`
- `.method public final shouldInitializeNavBar()Z`

### `smali_classes21/X/0uaA.smali`

- `.class public abstract LX/0uaA;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "LobbyBaseFragment"`
- `.field public A00:I`
- `.field public A01:Landroid/view/Window;`
- `.method public onFragmentCreate(Landroid/os/Bundle;)V`
- `.method public onViewCreated(Landroid/view/View;Landroid/os/Bundle;)V`
- Line 78: `invoke-virtual {v0, v2}, Landroid/view/Window;->setNavigationBarColor(I)V`

### `smali_classes21/com/facebook/katana/settings/navbarpreferenceactivity/FbPreferenceActivityWithNavBar.smali`

- `.class public abstract Lcom/facebook/katana/settings/navbarpreferenceactivity/FbPreferenceActivityWithNavBar;`
- `.field public headerTitle:Ljava/lang/String;`
- `.method public constructor <init>()V`
- `.method public static A0A(Landroid/content/Context;Landroid/preference/Preference$OnPreferenceChangeListener;LX/01Fs;Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Lcom/facebook/widget/prefs/OrcaCheckBoxPreference;`
- `.method public final getHeaderTitle()Ljava/lang/String;`
- `.method public final setHeaderTitle(Ljava/lang/String;)V`

### `smali_classes21/com/facebook/navigation/tabbar/ui/tabcustomization/TabBarBadgeSettingsActivity.smali`

- `.class public final Lcom/facebook/navigation/tabbar/ui/tabcustomization/TabBarBadgeSettingsActivity;`
- `.field public static final A09:LX/12cZ;`
- `.field public A00:Landroid/preference/PreferenceScreen;`
- `.field public final A01:LX/00xe;`
- `.field public final A02:LX/00xe;`
- `.field public final A03:LX/00xe;`
- `.field public final A04:LX/00xe;`
- `.field public final A05:Ljava/util/HashMap;`
- `.field public final A06:LX/00nI;`
- `.field public final A07:LX/00nI;`
- `.field public final A08:LX/00nI;`
- `.method public static constructor <clinit>()V`
- `.method public constructor <init>()V`
- `.method public static final A01(Lcom/facebook/navigation/tabbar/state/model/TabTag;Lcom/facebook/navigation/tabbar/ui/tabcustomization/TabBarBadgeSettingsActivity;Z)Landroid/graphics/drawable/LayerDrawable;`
- `.method public final synthetic analyticsProviderEnabled()Z`
- `.method public final getAnalyticsName()Ljava/lang/String;`
- `.method public final onActivityCreate(Landroid/os/Bundle;)V`
- `.method public final onDestroy()V`
- `.method public final onStart()V`
- Line 1: `.class public final Lcom/facebook/navigation/tabbar/ui/tabcustomization/TabBarBadgeSettingsActivity;`
- Line 43: `sput-object v0, Lcom/facebook/navigation/tabbar/ui/tabcustomization/TabBarBadgeSettingsActivity;->A09:LX/12cZ;`
- Line 57: `iput-object v0, p0, Lcom/facebook/navigation/tabbar/ui/tabcustomization/TabBarBadgeSettingsActivity;->A03:LX/00xe;`
- Line 71: `iput-object v0, p0, Lcom/facebook/navigation/tabbar/ui/tabcustomization/TabBarBadgeSettingsActivity;->A07:LX/00nI;`
- Line 83: `iput-object v0, p0, Lcom/facebook/navigation/tabbar/ui/tabcustomization/TabBarBadgeSettingsActivity;->A08:LX/00nI;`
- Line 91: `iput-object v0, p0, Lcom/facebook/navigation/tabbar/ui/tabcustomization/TabBarBadgeSettingsActivity;->A04:LX/00xe;`
- Line 99: `iput-object v0, p0, Lcom/facebook/navigation/tabbar/ui/tabcustomization/TabBarBadgeSettingsActivity;->A02:LX/00xe;`
- Line 111: `iput-object v0, p0, Lcom/facebook/navigation/tabbar/ui/tabcustomization/TabBarBadgeSettingsActivity;->A06:LX/00nI;`
- Line 117: `iput-object v0, p0, Lcom/facebook/navigation/tabbar/ui/tabcustomization/TabBarBadgeSettingsActivity;->A05:Ljava/util/HashMap;`
- Line 125: `iput-object v0, p0, Lcom/facebook/navigation/tabbar/ui/tabcustomization/TabBarBadgeSettingsActivity;->A01:LX/00xe;`
- Line 130: `.method public static final A01(Lcom/facebook/navigation/tabbar/state/model/TabTag;Lcom/facebook/navigation/tabbar/ui/tabcustomization/TabBarBadgeSettingsActivity;Z)Landroid/graphics/drawable/LayerDrawable;`
- Line 141: `iget-object v0, v14, Lcom/facebook/navigation/tabbar/ui/tabcustomization/TabBarBadgeSettingsActivity;->A02:LX/00xe;`

### `smali_classes22/X/0wqU.smali`

- `.class public final LX/0wqU;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "FbBloksScreenQueryFragment$setupScreenInsetsHandling$4"`
- `.field public final synthetic A00:Landroidx/fragment/app/FragmentActivity;`
- `.method public constructor <init>(Landroidx/fragment/app/FragmentActivity;)V`
- `.method public final run()V`
- Line 43: `invoke-virtual {v0, v1}, Lcom/meta/foa/shared/edgetoedge/EdgeToEdgeBase;->showNavigationBarBackground(Landroid/view/Window;)V`

### `smali_classes22/X/0wrU.smali`

- `.class public final LX/0wrU;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "FbScreenNavbarDelegate$navbarPreDrawListener$1$onPreDraw$1"`
- `.field public final synthetic A00:LX/02Le;`
- `.method public constructor <init>(LX/02Le;)V`
- `.method public final run()V`

### `smali_classes22/X/0x9a.smali`

- `.class public final LX/0x9a;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "FbBloksBottomSheetEntryFragment"`
- `.field public A00:Lcom/facebook/auth/usersession/FbUserSession;`
- `.method public constructor <init>()V`
- `.method public final initNavBarConfig()V`
- `.method public final onFragmentCreate(Landroid/os/Bundle;)V`
- `.method public final shouldInitializeNavBar()Z`

### `smali_classes22/X/0yvI.smali`

- `.class public final LX/0yvI;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "FbBloksScreenQueryFragment$setupScreenInsetsHandling$3"`
- `.field public final synthetic A00:Landroidx/fragment/app/FragmentActivity;`
- `.method public constructor <init>(Landroidx/fragment/app/FragmentActivity;)V`
- `.method public final run()V`
- Line 43: `invoke-virtual {v0, v1}, Lcom/meta/foa/shared/edgetoedge/EdgeToEdgeBase;->hideNavigationBarBackground(Landroid/view/Window;)V`

### `smali_classes22/X/0yvJ.smali`

- `.class public final LX/0yvJ;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "FbScreenNavbarDelegate$navbarPreDrawListener$1$onPreDraw$2"`
- `.field public final synthetic A00:LX/02Le;`
- `.method public constructor <init>(LX/02Le;)V`
- `.method public final run()V`

### `smali_classes22/X/0yvM.smali`

- `.class public final LX/0yvM;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "MSGBloksScreenFragment$onRenderSurface$2"`
- `.field public final synthetic A00:LX/0x9Q;`
- `.method public constructor <init>(LX/0x9Q;)V`
- `.method public final run()V`

### `smali_classes22/X/0z22.smali`

- `.class public final LX/0z22;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "FoaNativeFdsFullScreenFragment$navbarPreDrawListener$1$onPreDraw$1"`
- `.field public final synthetic A00:LX/02Le;`
- `.method public constructor <init>(LX/02Le;)V`
- `.method public final run()V`

### `smali_classes22/X/0z23.smali`

- `.class public final LX/0z23;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "FoaNativeFdsFullScreenFragment$navbarPreDrawListener$1$onPreDraw$2"`
- `.field public final synthetic A00:LX/02Le;`
- `.method public constructor <init>(LX/02Le;)V`
- `.method public final run()V`

### `smali_classes22/X/0z4r.smali`

- `.class public final LX/0z4r;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "TabbedPager$requestFdsTabBarRebuild$1"`
- `.field public final synthetic A00:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public final synthetic A01:LX/0xbB;`
- `.method public constructor <init>(Lcom/facebook/auth/usersession/FbUserSession;LX/0xbB;)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "TabbedPager$requestFdsTabBarRebuild$1"`

### `smali_classes24/X/13UA.smali`

- `.class public final LX/13UA;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "DeviceOnlyLocationSettingsFragment"`
- `.field public A00:LX/1559;`
- `.field public A01:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public A02:Lcom/facebook/litho/LithoView;`
- `.field public A03:LX/01lq;`
- `.field public A04:LX/15JJ;`
- `.field public final A05:LX/0eg7;`
- `.method public constructor <init>()V`
- `.method public final initNavBarConfig()V`
- `.method public final onCreateView(Landroid/view/LayoutInflater;Landroid/view/ViewGroup;Landroid/os/Bundle;)Landroid/view/View;`
- `.method public final onFragmentCreate(Landroid/os/Bundle;)V`
- `.method public final onResume()V`
- `.method public final onStart()V`
- `.method public final shouldInitializeNavBar()Z`

### `smali_classes24/X/16I8.smali`

- `.class public final LX/16I8;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "NavigationBarController$updateSubNavBar$1"`
- `.field public final synthetic A00:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public final synthetic A01:Lcom/facebook/common/util/Either;`
- `.field public final synthetic A02:LX/02Le;`
- `.field public final synthetic A03:LX/0BqA;`
- `.method public constructor <init>(Lcom/facebook/auth/usersession/FbUserSession;Lcom/facebook/common/util/Either;LX/02Le;LX/0BqA;)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "NavigationBarController$updateSubNavBar$1"`

### `smali_classes24/com/facebook/messaginginblue/inbox/plugins/inboxsubnavbar/generalsubnavbar/GeneralSubNavBarItemImplementation.smali`

- `.class public final Lcom/facebook/messaginginblue/inbox/plugins/inboxsubnavbar/generalsubnavbar/GeneralSubNavBarItemImplementation;`
- `.field public final A00:Landroid/content/Context;`
- `.field public final A01:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public final A02:LX/0GCI;`
- `.field public final A03:LX/04OM;`
- `.field public final A04:LX/04OC;`
- `.method public constructor <init>(Landroid/content/Context;Lcom/facebook/auth/usersession/FbUserSession;LX/0GCI;LX/04OM;LX/04OC;)V`

### `smali_classes24/com/facebook/messaginginblue/inbox/plugins/inboxsubnavbar/messagerequestssubnavbar/MessageRequestsSubNavBarItemImplementation.smali`

- `.class public final Lcom/facebook/messaginginblue/inbox/plugins/inboxsubnavbar/messagerequestssubnavbar/MessageRequestsSubNavBarItemImplementation;`
- `.field public final A00:Landroid/content/Context;`
- `.field public final A01:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public final A02:LX/01CA;`
- `.field public final A03:LX/01CA;`
- `.field public final A04:LX/0GCI;`
- `.field public final A05:LX/04OM;`
- `.field public final A06:LX/04OC;`
- `.field public final A07:LX/0GC7;`
- `.method public constructor <init>(Landroid/content/Context;Lcom/facebook/auth/usersession/FbUserSession;LX/0GCI;LX/04OM;LX/04OC;LX/0GC7;)V`

### `smali_classes24/com/facebook/messaginginblue/inbox/plugins/inboxsubnavbar/primarysubnavbar/PrimarySubNavBarItemImplementation.smali`

- `.class public final Lcom/facebook/messaginginblue/inbox/plugins/inboxsubnavbar/primarysubnavbar/PrimarySubNavBarItemImplementation;`
- `.field public final A00:Landroid/content/Context;`
- `.field public final A01:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public final A02:LX/0GCI;`
- `.field public final A03:LX/04OM;`
- `.field public final A04:LX/04OC;`
- `.method public constructor <init>(Landroid/content/Context;Lcom/facebook/auth/usersession/FbUserSession;LX/0GCI;LX/04OM;LX/04OC;)V`

### `smali_classes24/com/facebookpay/widget/navibar/NavigationBar.smali`

- `.class public final Lcom/facebookpay/widget/navibar/NavigationBar;`
- `.field public static final synthetic A0a:[LX/00vt;`
- `.field public A00:I`
- `.field public A01:I`
- `.field public A02:I`
- `.field public A03:Landroid/view/View;`
- `.field public A04:Landroid/widget/ImageView;`
- `.field public A05:Landroid/widget/ImageView;`
- `.field public A06:Landroid/widget/ImageView;`
- `.field public A07:Landroid/widget/LinearLayout;`
- `.field public A08:Landroid/widget/LinearLayout;`
- `.field public A09:Landroid/widget/LinearLayout;`
- `.field public A0A:Landroid/widget/ProgressBar;`
- `.field public A0B:Landroid/widget/TextView;`
- `.field public A0C:Landroid/widget/TextView;`
- `.field public A0D:Landroid/widget/TextView;`
- `.field public A0E:LX/0Nf6;`
- `.field public A0F:Z`
- `.field public final A0G:LX/15Ou;`
- `.field public final A0H:LX/039o;`
- `.field public final A0I:LX/039o;`
- `.field public final A0J:LX/039o;`
- `.field public final A0K:LX/039o;`
- `.field public final A0L:LX/039o;`
- Line 1: `.class public final Lcom/facebookpay/widget/navibar/NavigationBar;`
- Line 92: `const-class v10, Lcom/facebookpay/widget/navibar/NavigationBar;`
- Line 274: `sput-object v0, Lcom/facebookpay/widget/navibar/NavigationBar;->A0a:[LX/00vt;`
- Line 288: `invoke-direct {p0, p1, v0, v1}, Lcom/facebookpay/widget/navibar/NavigationBar;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V`
- Line 305: `invoke-direct {p0, p1, p2, v0}, Lcom/facebookpay/widget/navibar/NavigationBar;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V`
- Line 328: `invoke-direct {v0, p0, v3}, LX/15Ou;-><init>(Lcom/facebookpay/widget/navibar/NavigationBar;I)V`
- Line 330: `iput-object v0, p0, Lcom/facebookpay/widget/navibar/NavigationBar;->A0W:LX/15Ou;`
- Line 335: `invoke-direct {v0, p0, v6}, LX/15Ou;-><init>(Lcom/facebookpay/widget/navibar/NavigationBar;I)V`
- Line 337: `iput-object v0, p0, Lcom/facebookpay/widget/navibar/NavigationBar;->A0G:LX/15Ou;`
- Line 344: `invoke-direct {v0, p0, v5}, LX/15Ou;-><init>(Lcom/facebookpay/widget/navibar/NavigationBar;I)V`
- Line 346: `iput-object v0, p0, Lcom/facebookpay/widget/navibar/NavigationBar;->A0X:LX/15Ou;`
- Line 356: `iput-object v0, p0, Lcom/facebookpay/widget/navibar/NavigationBar;->A0U:LX/039o;`

### `smali_classes25/X/177t.smali`

- `.class public final LX/177t;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "WatchAndShopFragment"`
- `.field public A00:Landroidx/fragment/app/Fragment;`
- `.field public A01:LX/0t4e;`
- `.field public A02:LX/02cv;`
- `.field public A03:Lcom/facebook/navigation/navbar/NavigationBar;`
- `.field public A04:Z`
- `.field public A05:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public final A06:Landroid/view/ViewTreeObserver$OnPreDrawListener;`
- `.field public final A07:Landroid/view/ViewTreeObserver$OnPreDrawListener;`
- `.field public final A08:LX/00xe;`
- `.field public final A09:Lcom/google/common/base/Optional;`
- `.field public final A0A:LX/00ev;`
- `.method public constructor <init>()V`
- `.method public final synthetic isNavigationAnalyticsOptOutEnabled()Z`
- `.method public final onCreateView(Landroid/view/LayoutInflater;Landroid/view/ViewGroup;Landroid/os/Bundle;)Landroid/view/View;`
- `.method public final onDestroyView()V`
- `.method public final onFragmentCreate(Landroid/os/Bundle;)V`
- `.method public final onViewCreated(Landroid/view/View;Landroid/os/Bundle;)V`
- Line 21: `.field public A03:Lcom/facebook/navigation/navbar/NavigationBar;`
- Line 136: `iget-object v0, p0, LX/177t;->A03:Lcom/facebook/navigation/navbar/NavigationBar;`
- Line 151: `iget-object v0, p0, LX/177t;->A03:Lcom/facebook/navigation/navbar/NavigationBar;`
- Line 168: `iput-object v0, p0, LX/177t;->A03:Lcom/facebook/navigation/navbar/NavigationBar;`
- Line 610: `new-instance v5, Lcom/facebook/navigation/navbar/NavigationBar;`
- Line 612: `invoke-direct {v5, v4, v2, v0}, Lcom/facebook/navigation/navbar/NavigationBar;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V`
- Line 622: `iput-object v5, v1, LX/177t;->A03:Lcom/facebook/navigation/navbar/NavigationBar;`
- Line 638: `iput-object v5, v0, LX/02Le;->A01:Lcom/facebook/navigation/navbar/NavigationBar;`
- Line 644: `iput-boolean v12, v5, Lcom/facebook/navigation/navbar/NavigationBar;->A0F:Z`
- Line 2606: `new-instance v5, Lcom/facebook/navigation/navbar/NavigationBar;`
- Line 2608: `invoke-direct {v5, v4, v2, v0}, Lcom/facebook/navigation/navbar/NavigationBar;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V`
- Line 2622: `iput-object v5, v1, LX/177t;->A03:Lcom/facebook/navigation/navbar/NavigationBar;`

### `smali_classes25/X/19Lo.smali`

- `.class public final LX/19Lo;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "MessengerPeekStateController$maybeShowTooltip$1"`
- `.field public final synthetic A00:LX/02KY;`
- `.method public constructor <init>(LX/02KY;)V`
- `.method public final run()V`
- Line 61: `check-cast v2, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 73: `iget-object v0, v2, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A0J:LX/0eer;`
- Line 77: `iget-object v0, v2, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A0x:LX/00xe;`
- Line 99: `iget-object v0, v2, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A13:LX/00xe;`
- Line 107: `invoke-static {v2}, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A05(Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;)LX/01CX;`

### `smali_classes25/X/19MU.smali`

- `.class public final LX/19MU;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "WordmarkNavigationBar$maybeScheduleTyaNux$showRunnable$1"`
- `.field public final synthetic A00:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- `.method public constructor <init>(Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "WordmarkNavigationBar$maybeScheduleTyaNux$showRunnable$1"`
- Line 14: `.field public final synthetic A00:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 18: `.method public constructor <init>(Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;)V`
- Line 21: `iput-object p1, p0, LX/19MU;->A00:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 35: `iget-object v3, v0, LX/19MU;->A00:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 39: `iput-object v4, v3, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A0X:Ljava/lang/Runnable;`
- Line 42: `invoke-static {v3}, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A0C(Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;)Lcom/facebook/prefs/shared/FbSharedPreferences;`
- Line 46: `sget-object v0, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A1Y:LX/01Fs;`
- Line 56: `iget-boolean v0, v3, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A0b:Z`
- Line 60: `iput-boolean v13, v3, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A0e:Z`
- Line 73: `iget-object v0, v3, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A0Q:Ljava/lang/Integer;`
- Line 109: `iput-object v2, v3, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A0B:LX/0oIG;`

### `smali_classes25/X/19MV.smali`

- `.class public final LX/19MV;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "WordmarkNavigationBar$scheduleTitleOverrideRefresh$1"`
- `.field public final synthetic A00:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- `.method public constructor <init>(Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "WordmarkNavigationBar$scheduleTitleOverrideRefresh$1"`
- Line 14: `.field public final synthetic A00:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 18: `.method public constructor <init>(Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;)V`
- Line 21: `iput-object p1, p0, LX/19MV;->A00:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 33: `iget-object v0, p0, LX/19MV;->A00:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 35: `invoke-static {v0}, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A0R(Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;)V`

### `smali_classes25/X/19Ov.smali`

- `.class public final LX/19Ov;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "MessengerPeekStateController$maybeHideAvatarAndTooltip$1"`
- `.field public final synthetic A00:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public final synthetic A01:LX/02KY;`
- `.method public constructor <init>(Lcom/facebook/auth/usersession/FbUserSession;LX/02KY;)V`
- `.method public final run()V`
- Line 43: `check-cast v0, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 45: `iget-object v5, v0, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A0C:LX/04tK;`
- Line 413: `invoke-interface {v0}, LX/06Aj;->getCurrentTab()Lcom/facebook/navigation/tabbar/state/model/TabTag;`
- Line 419: `iget-wide v5, v0, Lcom/facebook/navigation/tabbar/state/model/TabTag;->A03:J`

### `smali_classes25/X/19PV.smali`

- `.class public final LX/19PV;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "WordmarkNavigationBar$init$1"`
- `.field public final synthetic A00:Landroid/content/Context;`
- `.field public final synthetic A01:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- `.method public constructor <init>(Landroid/content/Context;Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "WordmarkNavigationBar$init$1"`
- Line 16: `.field public final synthetic A01:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 20: `.method public constructor <init>(Landroid/content/Context;Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;)V`
- Line 25: `iput-object p2, p0, LX/19PV;->A01:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 39: `iget-object v1, p0, LX/19PV;->A01:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 43: `invoke-static {v0, v1}, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A0H(Landroid/content/Context;Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;)V`

### `smali_classes25/X/19PW.smali`

- `.class public final LX/19PW;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "WordmarkNavigationBar$scheduleTyaNuxDismissalIfNeeded$dismissRunnable$1"`
- `.field public final synthetic A00:LX/0Ba4;`
- `.field public final synthetic A01:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- `.method public constructor <init>(LX/0Ba4;Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "WordmarkNavigationBar$scheduleTyaNuxDismissalIfNeeded$dismissRunnable$1"`
- Line 16: `.field public final synthetic A01:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 20: `.method public constructor <init>(LX/0Ba4;Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;)V`
- Line 23: `iput-object p2, p0, LX/19PW;->A01:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 37: `iget-object v2, p0, LX/19PW;->A01:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 39: `sget-object v0, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A1Y:LX/01Fs;`
- Line 41: `iget-object v0, v2, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A0W:Ljava/lang/Runnable;`
- Line 45: `iget-object v1, v2, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A0A:LX/0Ba4;`
- Line 51: `invoke-static {v2}, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A0O(Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;)V`

### `smali_classes25/X/19Rj.smali`

- `.class public final LX/19Rj;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "WordmarkNavigationBar$showTyaNuxIfNeeded$confirmationRunnable$1"`
- `.field public final synthetic A00:LX/0Ba4;`
- `.field public final synthetic A01:LX/0oIG;`
- `.field public final synthetic A02:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- `.method public constructor <init>(LX/0Ba4;LX/0oIG;Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "WordmarkNavigationBar$showTyaNuxIfNeeded$confirmationRunnable$1"`
- Line 18: `.field public final synthetic A02:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 22: `.method public constructor <init>(LX/0Ba4;LX/0oIG;Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;)V`
- Line 25: `iput-object p3, p0, LX/19Rj;->A02:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 41: `iget-object v4, p0, LX/19Rj;->A02:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 43: `sget-object v0, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A1Y:LX/01Fs;`
- Line 45: `iget-object v0, v4, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A0V:Ljava/lang/Runnable;`
- Line 51: `iput-object v0, v4, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A05:Landroid/view/View;`
- Line 53: `iput-object v0, v4, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A0V:Ljava/lang/Runnable;`
- Line 99: `invoke-static {v4}, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A0C(Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;)Lcom/facebook/prefs/shared/FbSharedPreferences;`
- Line 103: `sget-object v1, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A1Y:LX/01Fs;`
- Line 113: `invoke-static {v4}, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A0O(Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;)V`

### `smali_classes25/X/19TK.smali`

- `.class public final LX/19TK;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "WordmarkNavigationBar$setupLithoWordmarkNavbar$2"`
- `.field public final synthetic A00:I`
- `.field public final synthetic A01:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public final synthetic A02:Lcom/facebook/litho/LithoView;`
- `.field public final synthetic A03:LX/049S;`
- `.field public final synthetic A04:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- `.field public final synthetic A05:Z`
- `.method public constructor <init>(Lcom/facebook/auth/usersession/FbUserSession;Lcom/facebook/litho/LithoView;LX/049S;Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;IZ)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "WordmarkNavigationBar$setupLithoWordmarkNavbar$2"`
- Line 22: `.field public final synthetic A04:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 28: `.method public constructor <init>(Lcom/facebook/auth/usersession/FbUserSession;Lcom/facebook/litho/LithoView;LX/049S;Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;IZ)V`
- Line 31: `iput-object p4, p0, LX/19TK;->A04:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 53: `iget-object v5, p0, LX/19TK;->A04:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 59: `invoke-static {v1, v0, v5}, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A06(Lcom/facebook/auth/usersession/FbUserSession;LX/049S;Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;)LX/0By9;`
- Line 75: `invoke-static {v5, v1, v0}, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A0T(Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;Lkotlin/jvm/functions/Function0;I)V`

### `smali_classes25/com/facebook/navigation/navbar/legacy/wordmark/debug/WordmarkDelightsPreferencesActivity.smali`

- `.class public Lcom/facebook/navigation/navbar/legacy/wordmark/debug/WordmarkDelightsPreferencesActivity;`
- `.field public A00:LX/18Dh;`
- `.field public A01:LX/00xe;`
- `.method public constructor <init>()V`
- `.method public final JTE(Landroid/os/Bundle;)V`
- `.method public final JTQ(IILandroid/content/Intent;)V`
- `.method public final JXR()V`
- `.method public final JhJ(I)Landroid/app/Dialog;`
- `.method public final Jjn()V`
- `.method public final KDW()V`
- `.method public final KNs()V`
- `.method public final KOW()V`
- `.method public final KW8()V`
- `.method public final KXa()V`
- `.method public final onActivityCreate(Landroid/os/Bundle;)V`
- `.method public final onActivityNewIntent(Landroid/content/Intent;)V`
- `.method public final onActivityResult(IILandroid/content/Intent;)V`
- `.method public final onBackPressed()V`
- `.method public final onBeforeActivityCreate(Landroid/os/Bundle;)V`
- `.method public final onCreateDialog(I)Landroid/app/Dialog;`
- `.method public final onDestroy()V`
- `.method public final onPause()V`
- `.method public final onRestart()V`
- `.method public final onResume()V`

### `smali_classes3/X/03ks.smali`

- `.class public final LX/03ks;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "FbMainTabActivityJewelController$getTrackedCountWithLogging$1"`
- `.field public final synthetic A00:I`
- `.field public final synthetic A01:I`
- `.field public final synthetic A02:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public final synthetic A03:LX/021M;`
- `.field public final synthetic A04:Lcom/facebook/navigation/tabbar/state/model/TabTag;`
- `.method public constructor <init>(Lcom/facebook/auth/usersession/FbUserSession;LX/021M;Lcom/facebook/navigation/tabbar/state/model/TabTag;II)V`
- `.method public final run()V`
- Line 22: `.field public final synthetic A04:Lcom/facebook/navigation/tabbar/state/model/TabTag;`
- Line 26: `.method public constructor <init>(Lcom/facebook/auth/usersession/FbUserSession;LX/021M;Lcom/facebook/navigation/tabbar/state/model/TabTag;II)V`
- Line 37: `iput-object p3, p0, LX/03ks;->A04:Lcom/facebook/navigation/tabbar/state/model/TabTag;`
- Line 77: `iget-object v2, p0, LX/03ks;->A04:Lcom/facebook/navigation/tabbar/state/model/TabTag;`
- Line 85: `const-string v0, "tab_bar_badge_decay"`
- Line 103: `iget-wide v2, v2, Lcom/facebook/navigation/tabbar/state/model/TabTag;->A03:J`

### `smali_classes3/X/03ku.smali`

- `.class public final LX/03ku;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "FbMainTabActivityJewelController$updateTabUnreadCount$2"`
- `.field public final synthetic A00:I`
- `.field public final synthetic A01:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public final synthetic A02:LX/021M;`
- `.field public final synthetic A03:Lcom/facebook/navigation/tabbar/state/model/TabTag;`
- `.field public final synthetic A04:LX/02PM;`
- `.field public final synthetic A05:Z`
- `.method public constructor <init>(Lcom/facebook/auth/usersession/FbUserSession;LX/021M;Lcom/facebook/navigation/tabbar/state/model/TabTag;LX/02PM;IZ)V`
- `.method public final run()V`
- Line 20: `.field public final synthetic A03:Lcom/facebook/navigation/tabbar/state/model/TabTag;`
- Line 28: `.method public constructor <init>(Lcom/facebook/auth/usersession/FbUserSession;LX/021M;Lcom/facebook/navigation/tabbar/state/model/TabTag;LX/02PM;IZ)V`
- Line 41: `iput-object p3, p0, LX/03ku;->A03:Lcom/facebook/navigation/tabbar/state/model/TabTag;`
- Line 88: `iget-object v0, p0, LX/03ku;->A03:Lcom/facebook/navigation/tabbar/state/model/TabTag;`
- Line 90: `iget-object v1, v0, Lcom/facebook/navigation/tabbar/state/model/TabTag;->A04:Ljava/lang/String;`

### `smali_classes3/X/03l7.smali`

- `.class public final LX/03l7;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "FbMainTabActivityJewelController$logTitleBarAnalytics$logTitleBarTask$1"`
- `.field public final synthetic A00:LX/021M;`
- `.method public constructor <init>(LX/021M;)V`
- `.method public final run()V`

### `smali_classes3/X/04A8.smali`

- `.class public final LX/04A8;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "MessageButtonConfigKt$getMessageButtonConfig$iconActionButtonConfigBuilder$2$1"`
- `.field public final synthetic A00:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public final synthetic A01:Ljava/lang/String;`
- `.method public constructor <init>(Ljava/lang/String;Lcom/facebook/auth/usersession/FbUserSession;)V`
- `.method public final run()V`
- Line 47: `const-string v0, "entry_point_navbar_global_icon_"`

### `smali_classes3/X/04Sw.smali`

- `.class public final LX/04Sw;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "FbChromeFragment$moveAccessibilityFocusToNavBar$1"`
- `.field public final synthetic A00:Lcom/facebook/navigation/navbar/NavigationBar;`
- `.method public constructor <init>(Lcom/facebook/navigation/navbar/NavigationBar;)V`
- `.method public final run()V`
- Line 14: `.field public final synthetic A00:Lcom/facebook/navigation/navbar/NavigationBar;`
- Line 18: `.method public constructor <init>(Lcom/facebook/navigation/navbar/NavigationBar;)V`
- Line 21: `iput-object p1, p0, LX/04Sw;->A00:Lcom/facebook/navigation/navbar/NavigationBar;`
- Line 33: `iget-object v2, p0, LX/04Sw;->A00:Lcom/facebook/navigation/navbar/NavigationBar;`

### `smali_classes3/X/04gz.smali`

- `.class public final LX/04gz;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "FbMainTabActivityJewelController$suppressTabUnreadCountsIfNecessary$1"`
- `.field public final synthetic A00:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public final synthetic A01:LX/021M;`
- `.method public constructor <init>(Lcom/facebook/auth/usersession/FbUserSession;LX/021M;)V`
- `.method public final run()V`
- Line 75: `check-cast v3, Lcom/facebook/navigation/tabbar/state/model/TabTag;`
- Line 93: `invoke-static {v2, v5, v3, v0}, LX/021M;->A00(Lcom/facebook/auth/usersession/FbUserSession;LX/021M;Lcom/facebook/navigation/tabbar/state/model/TabTag;I)I`
- Line 99: `invoke-static {v2, v5, v3, v1, v0}, LX/021M;->A05(Lcom/facebook/auth/usersession/FbUserSession;LX/021M;Lcom/facebook/navigation/tabbar/state/model/TabTag;IZ)V`

### `smali_classes3/X/04ii.smali`

- `.class public final LX/04ii;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "FbMainTabActivityJewelController$updateTabUnreadCount$1"`
- `.field public final synthetic A00:I`
- `.field public final synthetic A01:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public final synthetic A02:LX/021M;`
- `.field public final synthetic A03:LX/04mp;`
- `.field public final synthetic A04:Lcom/facebook/navigation/tabbar/state/model/TabTag;`
- `.field public final synthetic A05:Z`
- `.method public constructor <init>(Lcom/facebook/auth/usersession/FbUserSession;LX/021M;LX/04mp;Lcom/facebook/navigation/tabbar/state/model/TabTag;IZ)V`
- `.method public final run()V`
- Line 22: `.field public final synthetic A04:Lcom/facebook/navigation/tabbar/state/model/TabTag;`
- Line 28: `.method public constructor <init>(Lcom/facebook/auth/usersession/FbUserSession;LX/021M;LX/04mp;Lcom/facebook/navigation/tabbar/state/model/TabTag;IZ)V`
- Line 43: `iput-object p4, p0, LX/04ii;->A04:Lcom/facebook/navigation/tabbar/state/model/TabTag;`

### `smali_classes3/com/facebook/navigation/navbar/NavigationBar.smali`

- `.class public final Lcom/facebook/navigation/navbar/NavigationBar;`
- `.field public static final A0d:LX/02qt;`
- `.field public static final A0e:LX/02qt;`
- `.field public static final A0f:LX/02qt;`
- `.field public A00:I`
- `.field public A01:I`
- `.field public A02:Landroid/graphics/drawable/GradientDrawable;`
- `.field public A03:Landroid/view/View;`
- `.field public A04:LX/00aF;`
- `.field public A05:Lcom/facebook/litho/LithoView;`
- `.field public A06:Lcom/facebook/litho/LithoView;`
- `.field public A07:LX/049S;`
- `.field public A08:LX/02J4;`
- `.field public A09:LX/0mDx;`
- `.field public A0A:Ljava/lang/Runnable;`
- `.field public A0B:Ljava/lang/String;`
- `.field public A0C:Ljava/lang/ref/WeakReference;`
- `.field public A0D:Ljava/lang/ref/WeakReference;`
- `.field public A0E:Ljava/util/List;`
- `.field public A0F:Z`
- `.field public A0G:Z`
- `.field public final A0H:LX/01CA;`
- `.field public final A0I:LX/01CA;`
- `.field public final A0J:LX/01CA;`
- Line 1: `.class public final Lcom/facebook/navigation/navbar/NavigationBar;`
- Line 100: `sput-object v0, Lcom/facebook/navigation/navbar/NavigationBar;->A0d:LX/02qt;`
- Line 104: `sput-object v0, Lcom/facebook/navigation/navbar/NavigationBar;->A0e:LX/02qt;`
- Line 108: `sput-object v0, Lcom/facebook/navigation/navbar/NavigationBar;->A0f:LX/02qt;`
- Line 122: `invoke-direct {p0, p1, v0, v1}, Lcom/facebook/navigation/navbar/NavigationBar;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V`
- Line 139: `invoke-direct {p0, p1, p2, v0}, Lcom/facebook/navigation/navbar/NavigationBar;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V`
- Line 160: `iput v0, p0, Lcom/facebook/navigation/navbar/NavigationBar;->A00:I`
- Line 171: `iput-object v0, p0, Lcom/facebook/navigation/navbar/NavigationBar;->A0X:LX/00nI;`
- Line 182: `iput-object v0, p0, Lcom/facebook/navigation/navbar/NavigationBar;->A0W:LX/00nI;`
- Line 187: `iput-object v0, p0, Lcom/facebook/navigation/navbar/NavigationBar;->A0B:Ljava/lang/String;`
- Line 193: `iput-object v0, p0, Lcom/facebook/navigation/navbar/NavigationBar;->A0E:Ljava/util/List;`
- Line 202: `iput-object v0, p0, Lcom/facebook/navigation/navbar/NavigationBar;->A0Q:LX/01CA;`

### `smali_classes4/X/04t8.smali`

- `.class public final LX/04t8;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "WordmarkNavigationBar$initSlidingPanelEntryButton$1"`
- `.field public final synthetic A00:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public final synthetic A01:Lcom/facebook/litho/ComponentTree;`
- `.field public final synthetic A02:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- `.method public constructor <init>(Lcom/facebook/auth/usersession/FbUserSession;Lcom/facebook/litho/ComponentTree;Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "WordmarkNavigationBar$initSlidingPanelEntryButton$1"`
- Line 18: `.field public final synthetic A02:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 22: `.method public constructor <init>(Lcom/facebook/auth/usersession/FbUserSession;Lcom/facebook/litho/ComponentTree;Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;)V`
- Line 27: `iput-object p3, p0, LX/04t8;->A02:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 43: `iget-object v2, p0, LX/04t8;->A02:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 55: `sget-object v0, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A1Y:LX/01Fs;`
- Line 57: `iget-object v7, v2, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A1K:Ljava/lang/Integer;`
- Line 59: `iget-boolean v9, v2, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A0a:Z`

### `smali_classes4/X/04tD.smali`

- `.class public final LX/04tD;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "WordmarkNavigationBar$loadContentDescriptionAsync$1"`
- `.field public final synthetic A00:Landroid/view/View;`
- `.field public final synthetic A01:Ljava/lang/String;`
- `.method public constructor <init>(Landroid/view/View;Ljava/lang/String;)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "WordmarkNavigationBar$loadContentDescriptionAsync$1"`

### `smali_classes4/X/04tE.smali`

- `.class public final LX/04tE;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "WordmarkNavigationBar$loadContentDescriptionAsync$1$1"`
- `.field public final synthetic A00:Landroid/view/View;`
- `.field public final synthetic A01:Ljava/lang/String;`
- `.method public constructor <init>(Landroid/view/View;Ljava/lang/String;)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "WordmarkNavigationBar$loadContentDescriptionAsync$1$1"`

### `smali_classes4/X/04tX.smali`

- `.class public final LX/04tX;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "WordmarkNavigationBar$initContents$2"`
- `.field public final synthetic A00:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- `.method public constructor <init>(Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "WordmarkNavigationBar$initContents$2"`
- Line 14: `.field public final synthetic A00:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 18: `.method public constructor <init>(Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;)V`
- Line 21: `iput-object p1, p0, LX/04tX;->A00:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 33: `iget-object v3, p0, LX/04tX;->A00:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 35: `sget-object v0, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A1Y:LX/01Fs;`
- Line 37: `iget-object v4, v3, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A08:LX/04tU;`
- Line 41: `invoke-static {v3}, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A04(Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;)Lcom/facebook/auth/usersession/FbUserSession;`
- Line 156: `iget-object v5, v3, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A08:LX/04tU;`
- Line 160: `invoke-static {v3}, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A04(Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;)Lcom/facebook/auth/usersession/FbUserSession;`

### `smali_classes4/X/05ID.smali`

- `.class public final LX/05ID;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "AdditionalProfileNavbarPhotoFetcher$subscribeAndFetchIfNeeded$1"`
- `.field public final synthetic A00:LX/02VE;`
- `.method public constructor <init>(LX/02VE;)V`
- `.method public final run()V`

### `smali_classes4/X/07Br.smali`

- `.class public final LX/07Br;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "WordmarkNavigationBar$setupDmaConsentFlagChangeListener$dmaConsentChangeListener$1$onDmaConsentChanged$1"`
- `.field public final synthetic A00:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- `.method public constructor <init>(Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "WordmarkNavigationBar$setupDmaConsentFlagChangeListener$dmaConsentChangeListener$1$onDmaConsentChanged$1"`
- Line 14: `.field public final synthetic A00:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 18: `.method public constructor <init>(Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;)V`
- Line 21: `iput-object p1, p0, LX/07Br;->A00:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 33: `iget-object v5, p0, LX/07Br;->A00:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 35: `iget-object v0, v5, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A16:LX/00xe;`
- Line 43: `invoke-static {v5}, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A04(Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;)Lcom/facebook/auth/usersession/FbUserSession;`
- Line 51: `iget-object v4, v5, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A0C:LX/04tK;`
- Line 57: `invoke-static {v5}, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A04(Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;)Lcom/facebook/auth/usersession/FbUserSession;`
- Line 70: `invoke-static {v2, v3, v1, v0, v5}, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A02(Landroid/content/Context;Lcom/facebook/auth/usersession/FbUserSession;LX/01ZD;LX/01cs;Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;)Landroid/graphics/drawable/Drawable;`
- Line 82: `invoke-static {v5}, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A04(Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;)Lcom/facebook/auth/usersession/FbUserSession;`

### `smali_classes4/com/facebook/navigation/navbar/legacy/wordmark/WordmarkDelightsControllerAppJob.smali`

- `.class public final Lcom/facebook/navigation/navbar/legacy/wordmark/WordmarkDelightsControllerAppJob;`
- `.field public static final A00:Ljava/util/concurrent/atomic/AtomicBoolean;`
- `.method public static constructor <clinit>()V`
- `.method public constructor <init>()V`
- `.method public static final A00()V`

### `smali_classes6/X/0838.smali`

- `.class public final LX/0838;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "TabBarLogger$createAndRegisterJewelCountContextChangeListener$1$onJewelCountContextChanged$1"`
- `.field public final synthetic A00:LX/03kv;`
- `.field public final synthetic A01:LX/01Yq;`
- `.field public final synthetic A02:Ljava/util/List;`
- `.method public constructor <init>(LX/03kv;LX/01Yq;Ljava/util/List;)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "TabBarLogger$createAndRegisterJewelCountContextChangeListener$1$onJewelCountContextChanged$1"`

### `smali_classes6/X/08ag.smali`

- `.class public final LX/08ag;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "TabbarAnimationManager$createTabOverlayView$1"`
- `.field public final synthetic A00:Landroid/view/ViewGroup;`
- `.field public final synthetic A01:Landroid/widget/LinearLayout$LayoutParams;`
- `.field public final synthetic A02:LX/08af;`
- `.method public constructor <init>(Landroid/view/ViewGroup;Landroid/widget/LinearLayout$LayoutParams;LX/08af;)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "TabbarAnimationManager$createTabOverlayView$1"`

### `smali_classes6/com/facebook/navigation/navbar/legacy/abtest/WhiteChromeActivityStack$WhiteChromeActivityLifecycleCallbacks.smali`

- `.class public final Lcom/facebook/navigation/navbar/legacy/abtest/WhiteChromeActivityStack$WhiteChromeActivityLifecycleCallbacks;`
- `.field public final synthetic A00:Lcom/facebook/navigation/navbar/legacy/abtest/WhiteChromeActivityStack;`
- `.method public constructor <init>(Lcom/facebook/navigation/navbar/legacy/abtest/WhiteChromeActivityStack;)V`
- `.method public final onActivityCreated(Landroid/app/Activity;Landroid/os/Bundle;)V`
- `.method public final onActivityDestroyed(Landroid/app/Activity;)V`
- `.method public final onActivityPaused(Landroid/app/Activity;)V`
- `.method public final onActivityResumed(Landroid/app/Activity;)V`
- `.method public final onActivitySaveInstanceState(Landroid/app/Activity;Landroid/os/Bundle;)V`
- `.method public final onActivityStarted(Landroid/app/Activity;)V`
- `.method public final onActivityStopped(Landroid/app/Activity;)V`

### `smali_classes6/com/facebook/navigation/navbar/legacy/abtest/WhiteChromeActivityStack.smali`

- `.class public final Lcom/facebook/navigation/navbar/legacy/abtest/WhiteChromeActivityStack;`
- `.field public A00:Ljava/lang/ref/WeakReference;`
- `.field public A01:Ljava/lang/ref/WeakReference;`
- `.field public A02:Z`
- `.field public A03:Z`
- `.method public constructor <init>()V`
- `.method public final A00()V`

### `smali_classes6/com/facebook/navigation/navbar/legacy/wordmark/campaigns/CampaignInitializer.smali`

- `.class public final Lcom/facebook/navigation/navbar/legacy/wordmark/campaigns/CampaignInitializer;`
- `.field public final A00:LX/00xd;`
- `.field public final A01:LX/00xd;`
- `.field public final A02:LX/00xd;`
- `.method public constructor <init>()V`
- `.method public final A00()V`

### `smali_classes6/com/facebook/navigation/tabbar/ui/animation/TabbarAnimationManagerAppJob.smali`

- `.class public final Lcom/facebook/navigation/tabbar/ui/animation/TabbarAnimationManagerAppJob;`
- `.method public constructor <init>()V`
- `.method public static final A00()V`
- Line 1: `.class public final Lcom/facebook/navigation/tabbar/ui/animation/TabbarAnimationManagerAppJob;`

### `smali_classes7/X/0B1Z.smali`

- `.class public final LX/0B1Z;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "FbMainTabActivityJewelController$maybeReshowCollapsedBadgeNumbers$1"`
- `.field public final synthetic A00:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public final synthetic A01:LX/021M;`
- `.method public constructor <init>(Lcom/facebook/auth/usersession/FbUserSession;LX/021M;)V`
- `.method public final run()V`
- Line 65: `check-cast v0, Lcom/facebook/navigation/tabbar/state/model/TabTag;`
- Line 71: `iget-wide v0, v0, Lcom/facebook/navigation/tabbar/state/model/TabTag;->A03:J`

### `smali_classes7/X/0Bhj.smali`

- `.class public final LX/0Bhj;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "TabBarController$maybeSubscribeProfilePhotoDrawable$subscriber$1$buildAndApplyIcon$1"`
- `.field public final synthetic A00:LX/0qG5;`
- `.field public final synthetic A01:LX/02NU;`
- `.field public final synthetic A02:LX/0Bhi;`
- `.field public final synthetic A03:Z`
- `.method public constructor <init>(LX/0qG5;LX/02NU;LX/0Bhi;Z)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "TabBarController$maybeSubscribeProfilePhotoDrawable$subscriber$1$buildAndApplyIcon$1"`

### `smali_classes7/X/0Bhp.smali`

- `.class public final LX/0Bhp;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "TabBarController$applyProfilePhotoToTab$1"`
- `.field public final synthetic A00:J`
- `.field public final synthetic A01:Landroid/graphics/drawable/Drawable;`
- `.field public final synthetic A02:LX/02NU;`
- `.field public final synthetic A03:Z`
- `.method public constructor <init>(Landroid/graphics/drawable/Drawable;LX/02NU;JZ)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "TabBarController$applyProfilePhotoToTab$1"`

### `smali_classes7/X/0BoK.smali`

- `.class public final LX/0BoK;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "FadingLegacyNavigationBar"`
- `.field public A00:F`
- `.field public A01:F`
- `.field public A02:I`
- `.field public A03:I`
- `.field public A04:I`
- `.field public A05:I`
- `.field public A06:I`
- `.field public A07:Z`
- `.field public A08:Z`
- `.field public A09:Z`
- `.field public final A0A:Landroid/graphics/drawable/Drawable;`
- `.method public constructor <init>(Landroid/content/Context;)V`
- `.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;)V`
- `.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V`
- `.method public synthetic constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;IILkotlin/jvm/internal/DefaultConstructorMarker;)V`
- `.method private final A02()V`
- `.method private final A05(F)V`
- `.method private final A06(F)V`
- `.method private final A07(FZ)V`
- `.method private final A08(I)V`
- `.method private final A09(F)Z`
- `.method public final A0g()V`
- Line 16: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "FadingLegacyNavigationBar"`

### `smali_classes7/X/0BwO.smali`

- `.class public final LX/0BwO;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "WordmarkNavigationBar$onDetachedFromWindow$1"`
- `.field public final synthetic A00:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- `.method public constructor <init>(Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "WordmarkNavigationBar$onDetachedFromWindow$1"`
- Line 14: `.field public final synthetic A00:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 18: `.method public constructor <init>(Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;)V`
- Line 21: `iput-object p1, p0, LX/0BwO;->A00:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 33: `iget-object v1, p0, LX/0BwO;->A00:Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;`
- Line 35: `sget-object v0, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A1Y:LX/01Fs;`
- Line 37: `iget-object v0, v1, Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;->A08:LX/04tU;`

### `smali_classes7/X/0By8.smali`

- `.class public final LX/0By8;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "NavigationBarController$buildNavBar$1"`
- `.field public final synthetic A00:Lcom/facebook/common/util/Either;`
- `.field public final synthetic A01:Lcom/facebook/navigation/navbar/NavigationBar;`
- `.field public final synthetic A02:LX/02Le;`
- `.field public final synthetic A03:LX/048K;`
- `.method public constructor <init>(Lcom/facebook/common/util/Either;Lcom/facebook/navigation/navbar/NavigationBar;LX/02Le;LX/048K;)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "NavigationBarController$buildNavBar$1"`
- Line 16: `.field public final synthetic A01:Lcom/facebook/navigation/navbar/NavigationBar;`
- Line 24: `.method public constructor <init>(Lcom/facebook/common/util/Either;Lcom/facebook/navigation/navbar/NavigationBar;LX/02Le;LX/048K;)V`
- Line 29: `iput-object p2, p0, LX/0By8;->A01:Lcom/facebook/navigation/navbar/NavigationBar;`
- Line 49: `iget-object v4, p0, LX/0By8;->A01:Lcom/facebook/navigation/navbar/NavigationBar;`
- Line 67: `invoke-virtual {v4, v1, v3, v0}, Lcom/facebook/navigation/navbar/NavigationBar;->A0L(Landroidx/fragment/app/Fragment;LX/049S;Ljava/lang/Runnable;)V`
- Line 84: `invoke-virtual {v4, v2, v3, v1, v0}, Lcom/facebook/navigation/navbar/NavigationBar;->A0K(Landroid/app/Activity;LX/049S;Ljava/lang/Runnable;Ljava/lang/String;)V`

### `smali_classes7/X/0C04.smali`

- `.class public final LX/0C04;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "LegacyNavigationBar$2"`
- `.field public final synthetic A00:LX/02RG;`
- `.method public constructor <init>(LX/02RG;)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "LegacyNavigationBar$2"`

### `smali_classes7/X/0C05.smali`

- `.class public final LX/0C05;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "LegacyNavigationBar$4"`
- `.field public final synthetic A00:LX/02RG;`
- `.method public constructor <init>(LX/02RG;)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "LegacyNavigationBar$4"`

### `smali_classes7/X/0CK4.smali`

- `.class public final LX/0CK4;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "RenderNavigationBarRunnable"`
- `.field public A00:Z`
- `.field public final A01:LX/01CA;`
- `.field public final A02:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public final A03:LX/01Hf;`
- `.field public final A04:Lcom/facebook/litho/LithoView;`
- `.method public constructor <init>(Lcom/facebook/auth/usersession/FbUserSession;LX/01Hf;Lcom/facebook/litho/LithoView;)V`
- `.method public final declared-synchronized run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "RenderNavigationBarRunnable"`

### `smali_classes7/X/0CWj.smali`

- `.class public final LX/0CWj;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "ProfileSwitcherNavBarUniversalButton$getIconButtonConfig$1"`
- `.field public final synthetic A00:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public final synthetic A01:Lcom/facebook/litho/LithoView;`
- `.method public constructor <init>(Lcom/facebook/auth/usersession/FbUserSession;Lcom/facebook/litho/LithoView;)V`
- `.method public final run()V`

### `smali_classes7/X/0Cyg.smali`

- `.class public final LX/0Cyg;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "BookmarkComponentsFragment"`
- `.field public A00:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public A01:Lcom/facebook/navigation/navbar/NavigationBar;`
- `.field public A02:LX/06RH;`
- `.field public A03:Ljava/lang/String;`
- `.field public A04:LX/0yb7;`
- `.field public A05:Lcom/facebook/litho/LithoView;`
- `.field public A06:LX/00xd;`
- `.field public A07:LX/00xd;`
- `.field public A08:Z`
- `.field public A09:Z`
- `.field public final A0A:LX/0Cyh;`
- `.field public final A0B:LX/02lk;`
- `.field public final A0C:LX/00xe;`
- `.field public final A0D:LX/00xe;`
- `.field public final A0E:LX/00xe;`
- `.field public final A0F:LX/01CA;`
- `.field public final A0G:LX/01CA;`
- `.field public final A0H:LX/01CA;`
- `.field public final A0I:LX/01CA;`
- `.field public final A0J:LX/01CA;`
- `.field public final A0K:LX/01CA;`
- `.field public final A0L:LX/01CA;`
- Line 27: `.field public A01:Lcom/facebook/navigation/navbar/NavigationBar;`
- Line 426: `new-instance v11, Lcom/facebook/navigation/navbar/NavigationBar;`
- Line 428: `invoke-direct {v11, v0, v6, v12}, Lcom/facebook/navigation/navbar/NavigationBar;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V`
- Line 434: `iput-object v11, p0, LX/0Cyg;->A01:Lcom/facebook/navigation/navbar/NavigationBar;`
- Line 484: `invoke-virtual/range {v5 .. v12}, LX/02Le;->A0F(Landroid/view/View;Landroid/view/ViewStub;Landroid/view/ViewStub;Landroid/view/Window;Landroidx/fragment/app/Fragment;Lcom/facebook/navigation/navbar/NavigationBar;Z)V`
- Line 950: `iget-object v0, v0, Lcom/facebook/navigation/tabbar/state/model/TabTag;->A04:Ljava/lang/String;`
- Line 1079: `iget-object v0, p0, LX/0Cyg;->A01:Lcom/facebook/navigation/navbar/NavigationBar;`
- Line 1135: `invoke-virtual {v0}, Lcom/facebook/navigation/tabbar/state/model/TabTag;->A01()I`
- Line 1666: `iget-object v0, p0, LX/0Cyg;->A01:Lcom/facebook/navigation/navbar/NavigationBar;`
- Line 1680: `iput-object v1, p0, LX/0Cyg;->A01:Lcom/facebook/navigation/navbar/NavigationBar;`

### `smali_classes7/X/0Daf.smali`

- `.class public final LX/0Daf;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "MarketplaceWarmupInitializer$onAppBackgrounded$1"`
- `.field public final synthetic A00:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public final synthetic A01:Lcom/facebook/marketplace/warmup/MarketplaceWarmupInitializer;`
- `.method public constructor <init>(Lcom/facebook/auth/usersession/FbUserSession;Lcom/facebook/marketplace/warmup/MarketplaceWarmupInitializer;)V`
- `.method public final run()V`
- Line 53: `iget-object v0, v0, LX/01Jo;->A01:Lcom/facebook/navigation/tabbar/state/model/TabTag;`
- Line 57: `iget-object v1, v0, Lcom/facebook/navigation/tabbar/state/model/TabTag;->A04:Ljava/lang/String;`

### `smali_classes7/com/facebook/navigation/navbar/logger/NavigationBarLoggerAppJob.smali`

- `.class public final Lcom/facebook/navigation/navbar/logger/NavigationBarLoggerAppJob;`
- `.method public constructor <init>()V`
- `.method public static final A00()V`
- Line 1: `.class public final Lcom/facebook/navigation/navbar/logger/NavigationBarLoggerAppJob;`

### `smali_classes8/X/0EjF.smali`

- `.class public final LX/0EjF;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "MarketplaceNavBarBadgeFetcher$executeQueryAfterTTRC$executeQueryRunnable$1"`
- `.field public final synthetic A00:Landroidx/fragment/app/Fragment;`
- `.field public final synthetic A01:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public final synthetic A02:LX/01ZD;`
- `.field public final synthetic A03:LX/0EjD;`
- `.field public final synthetic A04:LX/049S;`
- `.field public final synthetic A05:Lcom/google/common/util/concurrent/SettableFuture;`
- `.field public final synthetic A06:Ljava/util/concurrent/atomic/AtomicReference;`
- `.field public final synthetic A07:Lkotlin/jvm/functions/Function0;`
- `.field public final synthetic A08:Lkotlin/jvm/functions/Function1;`
- `.field public final synthetic A09:Lkotlin/jvm/functions/Function1;`
- `.field public final synthetic A0A:[Z`
- `.method public constructor <init>(Landroidx/fragment/app/Fragment;Lcom/facebook/auth/usersession/FbUserSession;LX/01ZD;LX/0EjD;LX/049S;Lcom/google/common/util/concurrent/SettableFuture;Ljava/util/concurrent/atomic/AtomicReference;Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function1;Lkotlin/jvm/functions/Function1;[Z)V`
- `.method public final run()V`

### `smali_classes8/X/0Emk.smali`

- `.class public final LX/0Emk;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "FbBloksScreenFragment$initNavBarConfig$1"`
- `.field public final synthetic A00:LX/09Vp;`
- `.method public constructor <init>(LX/09Vp;)V`
- `.method public final run()V`
- Line 47: `check-cast v3, Lcom/facebook/navigation/navbar/NavigationBar;`
- Line 81: `invoke-static {v1, v0, v3, v2}, LX/02Le;->A06(Lcom/facebook/auth/usersession/FbUserSession;Lcom/facebook/common/util/Either;Lcom/facebook/navigation/navbar/NavigationBar;LX/02Le;)V`

### `smali_classes8/X/0EnT.smali`

- `.class public final LX/0EnT;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "FbBloksScreenFragment$showNavBar$1"`
- `.field public final synthetic A00:LX/09Vp;`
- `.method public constructor <init>(LX/09Vp;)V`
- `.method public final run()V`

### `smali_classes8/X/0Epo.smali`

- `.class public LX/0Epo;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "SearchLegacyNavigationBar"`
- `.field public A00:LX/0E3Q;`
- `.field public final A01:LX/01CA;`
- `.field public final A02:LX/01CA;`
- `.method public constructor <init>(Landroid/content/Context;)V`
- `.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;)V`
- `.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V`
- `.method public synthetic constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;IILkotlin/jvm/internal/DefaultConstructorMarker;)V`
- `.method public final ACy(Z)V`
- `.method public final BUP(Ljava/lang/String;)V`
- `.method public final BUQ()V`
- `.method public final BUR()V`
- `.method public final BUS(Ljava/lang/String;)V`
- `.method public final BUT(Ljava/lang/String;)V`
- `.method public final Bot(I)V`
- `.method public final Gjj()LX/0E3Q;`
- `.method public final synthetic Jxp(Ljava/lang/Integer;Ljava/lang/Integer;Z)V`
- `.method public final LJ1(Ljava/util/List;)V`
- `.method public LNx(Z)V`
- `.method public LcT(F)V`
- `.method public M7L()Z`
- `.method public final onDetachedFromWindow()V`
- `.method public setTitleBarState(I)V`
- Line 11: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "SearchLegacyNavigationBar"`

### `smali_classes8/X/0F8C.smali`

- `.class public final LX/0F8C;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "FbBloksScreenQueryFragment$teardownScreenInsetsHandling$2"`
- `.field public final synthetic A00:Landroidx/fragment/app/FragmentActivity;`
- `.method public constructor <init>(Landroidx/fragment/app/FragmentActivity;)V`
- `.method public final run()V`
- Line 57: `invoke-virtual {v0, v1}, Lcom/meta/foa/shared/edgetoedge/EdgeToEdgeBase;->showNavigationBarBackground(Landroid/view/Window;)V`

### `smali_classes8/X/0FmI.smali`

- `.class public final LX/0FmI;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "SystemNavigationBarUtil$setNavigationBarColorInternal$1"`
- `.field public final synthetic A00:I`
- `.field public final synthetic A01:Landroid/view/Window;`
- `.method public constructor <init>(Landroid/view/Window;I)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "SystemNavigationBarUtil$setNavigationBarColorInternal$1"`
- Line 45: `invoke-virtual {v2, v1}, Landroid/view/Window;->setNavigationBarColor(I)V`

### `smali_classes8/X/0GA5.smali`

- `.class public final LX/0GA5;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "MessengerTabFragment"`
- `.field public A00:LX/0GtI;`
- `.field public A01:LX/0eg8;`
- `.method public constructor <init>()V`
- `.method public final initNavBarConfig()V`
- `.method public final onDestroy()V`
- `.method public final shouldInitializeNavBar()Z`

### `smali_classes8/X/0H41.smali`

- `.class public final LX/0H41;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "MarketplaceNavBarController$PendingMenuPresentation$registrationTimeout$1"`
- `.field public final synthetic A00:LX/0GpC;`
- `.method public constructor <init>(LX/0GpC;)V`
- `.method public final run()V`

### `smali_classes8/X/0H6U.smali`

- `.class public final LX/0H6U;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "MarketplaceNavBarBadgeFetcher$executeInboxBadgeQuery$1"`
- `.field public final synthetic A00:Landroidx/fragment/app/Fragment;`
- `.field public final synthetic A01:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public final synthetic A02:LX/01ZD;`
- `.field public final synthetic A03:LX/0EjD;`
- `.field public final synthetic A04:LX/049S;`
- `.field public final synthetic A05:Lcom/google/common/util/concurrent/SettableFuture;`
- `.field public final synthetic A06:Lkotlin/jvm/functions/Function0;`
- `.field public final synthetic A07:Lkotlin/jvm/functions/Function1;`
- `.field public final synthetic A08:Lkotlin/jvm/functions/Function1;`
- `.method public constructor <init>(Landroidx/fragment/app/Fragment;Lcom/facebook/auth/usersession/FbUserSession;LX/01ZD;LX/0EjD;LX/049S;Lcom/google/common/util/concurrent/SettableFuture;Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function1;Lkotlin/jvm/functions/Function1;)V`
- `.method public final run()V`

### `smali_classes9/X/0IbX.smali`

- `.class public final LX/0IbX;`
- `.field public static final __redex_internal_original_name:Ljava/lang/String; = "LegacyNavigationBarController$setupOnDmaConsentChangeListener$dmaConsentChangeListener$1$onDmaConsentChanged$1"`
- `.field public final synthetic A00:Lcom/facebook/auth/usersession/FbUserSession;`
- `.field public final synthetic A01:LX/02Nu;`
- `.method public constructor <init>(Lcom/facebook/auth/usersession/FbUserSession;LX/02Nu;)V`
- `.method public final run()V`
- Line 10: `.field public static final __redex_internal_original_name:Ljava/lang/String; = "LegacyNavigationBarController$setupOnDmaConsentChangeListener$dmaConsentChangeListener$1$onDmaConsentChanged$1"`

