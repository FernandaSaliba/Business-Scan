package com.rodertech.businessscan.util

import android.app.Activity
import android.content.Context
import android.widget.Toast
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.rodertech.businessscan.screens.PlanoType

class BillingManager(
    private val context: Context,
    private val onSubscriptionStatusChanged: (isPremium: Boolean) -> Unit
) : PurchasesUpdatedListener {

    companion object {
        // IDs exatos cadastrados no Google Play Console
        const val SUBSCRIPTION_MONTHLY_ID = "1_businessscan_monthly_sub" // R$ 29,90
        const val SUBSCRIPTION_YEARLY_ID = "2pro_yearly" // ID principal da assinatura
        const val BASE_PLAN_YEARLY_ID = "2annual-plan"   // ID do plano básico anual
    }

    private var billingClient: BillingClient = BillingClient.newBuilder(context)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build()
        )
        .build()

    private val productDetailsMap = mutableMapOf<String, ProductDetails>()
    private var isConnecting = false

    init {
        startConnection()
    }

    fun startConnection(onConnected: (() -> Unit)? = null) {
        if (billingClient.isReady) {
            querySubscriptionProducts()
            checkActiveSubscriptions()
            onConnected?.invoke()
            return
        }

        if (isConnecting) return
        isConnecting = true

        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                isConnecting = false
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    querySubscriptionProducts()
                    checkActiveSubscriptions()
                    onConnected?.invoke()
                }
            }

            override fun onBillingServiceDisconnected() {
                isConnecting = false
            }
        })
    }

    private fun querySubscriptionProducts() {
        if (!billingClient.isReady) return

        val productMonthly = QueryProductDetailsParams.Product.newBuilder()
            .setProductId(SUBSCRIPTION_MONTHLY_ID)
            .setProductType(BillingClient.ProductType.SUBS)
            .build()

        val productYearly = QueryProductDetailsParams.Product.newBuilder()
            .setProductId(SUBSCRIPTION_YEARLY_ID)
            .setProductType(BillingClient.ProductType.SUBS)
            .build()

        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(listOf(productMonthly, productYearly))
            .build()

        billingClient.queryProductDetailsAsync(params) { billingResult, queryProductDetailsResult ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                queryProductDetailsResult.productDetailsList.forEach { details ->
                    productDetailsMap[details.productId] = details
                }
            }
        }
    }

    fun launchPurchaseFlow(activity: Activity, planoType: PlanoType) {
        if (!billingClient.isReady) {
            startConnection {
                launchPurchaseFlow(activity, planoType)
            }
            return
        }

        val targetId = if (planoType == PlanoType.MENSAL) SUBSCRIPTION_MONTHLY_ID else SUBSCRIPTION_YEARLY_ID
        val details = productDetailsMap[targetId]

        if (details == null) {
            querySubscriptionProducts()
            Toast.makeText(context, "Carregando planos da Play Store, tente novamente em instantes.", Toast.LENGTH_SHORT).show()
            return
        }

        val offerDetails = if (planoType == PlanoType.ANUAL) {
            details.subscriptionOfferDetails?.firstOrNull { it.basePlanId == BASE_PLAN_YEARLY_ID }
                ?: details.subscriptionOfferDetails?.firstOrNull()
        } else {
            details.subscriptionOfferDetails?.firstOrNull()
        }

        val offerToken = offerDetails?.offerToken ?: ""

        val productDetailsParamsList = listOf(
            BillingFlowParams.ProductDetailsParams.newBuilder()
                .setProductDetails(details)
                .setOfferToken(offerToken)
                .build()
        )

        val billingFlowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(productDetailsParamsList)
            .build()

        billingClient.launchBillingFlow(activity, billingFlowParams)
    }

    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: MutableList<Purchase>?) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                purchases?.forEach { purchase ->
                    handlePurchase(purchase)
                }
            }
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                // Assinatura já ativa na conta Google: sincroniza imediatamente o status Pro
                checkActiveSubscriptions()
                onSubscriptionStatusChanged(true)
                Toast.makeText(context, "Assinatura Pro já ativa! Sincronizando seu acesso...", Toast.LENGTH_SHORT).show()
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                Toast.makeText(context, "Compra cancelada pelo usuário.", Toast.LENGTH_SHORT).show()
            }
            else -> {
                Toast.makeText(context, "Erro no pagamento: ${billingResult.debugMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun handlePurchase(purchase: Purchase) {
        if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
            if (!purchase.isAcknowledged) {
                val acknowledgePurchaseParams = AcknowledgePurchaseParams.newBuilder()
                    .setPurchaseToken(purchase.purchaseToken)
                    .build()

                billingClient.acknowledgePurchase(acknowledgePurchaseParams) { billingResult ->
                    if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                        onSubscriptionStatusChanged(true)
                        Toast.makeText(context, "Assinatura ativada com sucesso! 🎉", Toast.LENGTH_LONG).show()
                    }
                }
            } else {
                onSubscriptionStatusChanged(true)
            }
        }
    }

    fun checkActiveSubscriptions() {
        if (!billingClient.isReady) {
            startConnection()
            return
        }

        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()

        billingClient.queryPurchasesAsync(params) { billingResult, purchasesList ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                val validPurchases = purchasesList.filter { purchase ->
                    (purchase.products.contains(SUBSCRIPTION_MONTHLY_ID) || purchase.products.contains(SUBSCRIPTION_YEARLY_ID)) &&
                            purchase.purchaseState == Purchase.PurchaseState.PURCHASED
                }

                if (validPurchases.isNotEmpty()) {
                    validPurchases.forEach { purchase ->
                        if (!purchase.isAcknowledged) {
                            val acknowledgeParams = AcknowledgePurchaseParams.newBuilder()
                                .setPurchaseToken(purchase.purchaseToken)
                                .build()
                            billingClient.acknowledgePurchase(acknowledgeParams) { ackResult ->
                                if (ackResult.responseCode == BillingClient.BillingResponseCode.OK) {
                                    onSubscriptionStatusChanged(true)
                                }
                            }
                        } else {
                            onSubscriptionStatusChanged(true)
                        }
                    }
                }
                // Quando validPurchases está vazia, não sobrescrevemos automaticamente para false
                // para não apagar o status em leituras vazias transitórias ou contas de teste.
            }
        }
    }

    fun endConnection() {
        if (billingClient.isReady) {
            billingClient.endConnection()
        }
    }
}