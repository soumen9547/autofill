package com.example.smartautofill

import android.app.assist.AssistStructure
import android.os.CancellationSignal
import android.service.autofill.AutofillService
import android.service.autofill.Dataset
import android.service.autofill.FillCallback
import android.service.autofill.FillRequest
import android.service.autofill.FillResponse
import android.view.autofill.AutofillValue
import android.widget.RemoteViews
import android.util.Log

class SmartAutofillService : AutofillService() {

    override fun onFillRequest(
        request: FillRequest,
        cancellationSignal: CancellationSignal,
        callback: FillCallback
    ) {
        try {
            val saved = Store.read(this)
            if (saved.isEmpty()) {
                callback.onSuccess(null)
                return
            }

            val structure = request.fillContexts.lastOrNull()?.structure
            if (structure == null) {
                callback.onSuccess(null)
                return
            }

            val nodes = mutableListOf<AssistStructure.ViewNode>()
            collectNodes(structure, nodes)

            val datasetBuilder = Dataset.Builder()
            var matched = 0

            for (node in nodes) {
                val fieldKey = identifyField(node) ?: continue
                val value = saved[fieldKey] ?: continue
                val autofillId = node.autofillId ?: continue

                val presentation = RemoteViews(packageName, android.R.layout.simple_list_item_1).apply {
                    setTextViewText(android.R.id.text1, "$fieldKey: $value")
                }
                datasetBuilder.setValue(autofillId, AutofillValue.forText(value), presentation)
                matched++
            }

            if (matched == 0) {
                callback.onSuccess(null)
            } else {
                val response = FillResponse.Builder()
                    .addDataset(datasetBuilder.build())
                    .build()
                callback.onSuccess(response)
            }
        } catch (e: Exception) {
            Log.e("SmartAutofill", "Autofill request failed", e)
            callback.onFailure("Could not prepare autofill suggestions")
        }
    }

    private fun collectNodes(
        structure: AssistStructure,
        result: MutableList<AssistStructure.ViewNode>
    ) {
        for (i in 0 until structure.windowNodeCount) {
            collectNode(structure.getWindowNodeAt(i).rootViewNode, result)
        }
    }

    private fun collectNode(
        node: AssistStructure.ViewNode,
        result: MutableList<AssistStructure.ViewNode>
    ) {
        result.add(node)
        for (i in 0 until node.childCount) {
            collectNode(node.getChildAt(i), result)
        }
    }

    private fun identifyField(node: AssistStructure.ViewNode): String? {
        val candidates = listOfNotNull(
            node.autofillHints?.joinToString(" "),
            node.hint?.toString(),
            node.idEntry,
            node.className
        )
        val combined = candidates.joinToString(" ").lowercase()
        val known = listOf(
            "name", "email", "username", "password", "phone",
            "mobile", "tel", "address", "city", "postal", "zip"
        )
        return known.firstOrNull { key ->
            combined.contains(key)
        } ?: node.idEntry?.lowercase()?.takeIf { it.isNotBlank() }
    }

    override fun onSaveRequest(
        request: android.service.autofill.SaveRequest,
        callback: android.service.autofill.SaveCallback
    ) {
        callback.onSuccess()
    }
}
