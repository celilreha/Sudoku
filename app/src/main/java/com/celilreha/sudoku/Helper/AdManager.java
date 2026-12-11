package com.celilreha.sudoku.Helper;

import android.app.Activity;
import android.content.Context;
import android.util.Log;
import android.view.ViewGroup;

import androidx.annotation.NonNull;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;

public class AdManager {
    private static final String TAG = "AdManager";

    // =========================================================================
    // ADMOB CONFIGURATION - EASY SWITCH FOR PRODUCTION
    // Set ADS_ENABLED to true, USE_TEST_ADS to false, and replace REAL_*_ID
    // constants with your actual AdMob Ad Unit IDs once listed on Play Store!
    // =========================================================================
    public static final boolean ADS_ENABLED = false;
    public static final boolean USE_TEST_ADS = false;

    // Official AdMob Sample Test Ad Unit IDs (Google Provided)
    private static final String TEST_BANNER_ID = "ca-app-pub-3940256099942544/6300978111";
    private static final String TEST_INTERSTITIAL_ID = "ca-app-pub-3940256099942544/1033173712";
    private static final String TEST_REWARDED_ID = "ca-app-pub-3940256099942544/5224354917";

    // Real Production Ad Unit IDs (Replace with your actual AdMob IDs!)
    private static final String REAL_BANNER_ID = "ca-app-pub-XXXXXXXXXXXXXXXX/XXXXXXXXXX";
    private static final String REAL_INTERSTITIAL_ID = "ca-app-pub-XXXXXXXXXXXXXXXX/XXXXXXXXXX";
    private static final String REAL_REWARDED_ID = "ca-app-pub-XXXXXXXXXXXXXXXX/XXXXXXXXXX";

    private static boolean isInitialized = false;
    private static InterstitialAd mInterstitialAd;
    private static RewardedAd mRewardedAd;

    public interface OnRewardGrantedListener {
        void onRewardGranted();
    }

    public static String getBannerAdUnitId() {
        return USE_TEST_ADS ? TEST_BANNER_ID : REAL_BANNER_ID;
    }

    public static String getInterstitialAdUnitId() {
        return USE_TEST_ADS ? TEST_INTERSTITIAL_ID : REAL_INTERSTITIAL_ID;
    }

    public static String getRewardedAdUnitId() {
        return USE_TEST_ADS ? TEST_REWARDED_ID : REAL_REWARDED_ID;
    }

    public static void initialize(Context context) {
        if (!ADS_ENABLED) return;
        if (!isInitialized) {
            MobileAds.initialize(context, initializationStatus -> {
                Log.d(TAG, "AdMob MobileAds initialized.");
                isInitialized = true;
                preloadAds(context);
            });
        }
    }

    public static void preloadAds(Context context) {
        if (!ADS_ENABLED) return;
        preloadInterstitialAd(context);
        preloadRewardedAd(context);
    }

    // =========================================================================
    // BANNER ADS
    // =========================================================================
    public static void loadBannerAd(Activity activity, ViewGroup adContainer) {
        if (!ADS_ENABLED) {
            if (adContainer != null) {
                adContainer.setVisibility(android.view.View.GONE);
            }
            return;
        }
        if (activity == null || adContainer == null) return;

        try {
            adContainer.setVisibility(android.view.View.VISIBLE);
            AdView adView = new AdView(activity);
            adView.setAdSize(AdSize.BANNER);
            adView.setAdUnitId(getBannerAdUnitId());

            adContainer.removeAllViews();
            adContainer.addView(adView);

            AdRequest adRequest = new AdRequest.Builder().build();
            adView.loadAd(adRequest);
            Log.d(TAG, "Banner Ad loading with ID: " + getBannerAdUnitId());
        } catch (Exception e) {
            Log.e(TAG, "Error loading Banner Ad", e);
        }
    }

    // =========================================================================
    // INTERSTITIAL ADS (Bölüm Arası / Geçiş Reklamı)
    // =========================================================================
    public static void preloadInterstitialAd(Context context) {
        if (!ADS_ENABLED) return;
        AdRequest adRequest = new AdRequest.Builder().build();
        InterstitialAd.load(context, getInterstitialAdUnitId(), adRequest,
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                        mInterstitialAd = interstitialAd;
                        Log.d(TAG, "Interstitial Ad loaded successfully.");
                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                        mInterstitialAd = null;
                        Log.e(TAG, "Interstitial Ad failed to load: " + loadAdError.getMessage());
                    }
                });
    }

    public static void showInterstitialAd(Activity activity, Runnable onAdDismissed) {
        if (!ADS_ENABLED) {
            if (onAdDismissed != null) onAdDismissed.run();
            return;
        }
        if (mInterstitialAd != null && activity != null) {
            mInterstitialAd.show(activity);
            mInterstitialAd = null;
            preloadInterstitialAd(activity);
            if (onAdDismissed != null) onAdDismissed.run();
        } else {
            Log.d(TAG, "Interstitial Ad was not ready.");
            if (onAdDismissed != null) onAdDismissed.run();
            if (activity != null) preloadInterstitialAd(activity);
        }
    }

    // =========================================================================
    // REWARDED ADS (Ödüllü Reklam - 2x Jeton)
    // =========================================================================
    public static void preloadRewardedAd(Context context) {
        if (!ADS_ENABLED) return;
        AdRequest adRequest = new AdRequest.Builder().build();
        RewardedAd.load(context, getRewardedAdUnitId(), adRequest,
                new RewardedAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull RewardedAd rewardedAd) {
                        mRewardedAd = rewardedAd;
                        Log.d(TAG, "Rewarded Ad loaded successfully.");
                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                        mRewardedAd = null;
                        Log.e(TAG, "Rewarded Ad failed to load: " + loadAdError.getMessage());
                    }
                });
    }

    public static void showRewardedAd(Activity activity, OnRewardGrantedListener listener) {
        if (!ADS_ENABLED) {
            return;
        }
        if (mRewardedAd != null && activity != null) {
            mRewardedAd.show(activity, rewardItem -> {
                Log.d(TAG, "User earned reward from ad.");
                if (listener != null) {
                    listener.onRewardGranted();
                }
            });
            mRewardedAd = null;
            preloadRewardedAd(activity);
        } else {
            Log.d(TAG, "Rewarded Ad was not ready, providing fallback reward for testing.");
            if (listener != null) {
                listener.onRewardGranted();
            }
            if (activity != null) preloadRewardedAd(activity);
        }
    }
}
