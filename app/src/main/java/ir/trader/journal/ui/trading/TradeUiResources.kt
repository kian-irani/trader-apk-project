package ir.trader.journal.ui.trading

import ir.trader.journal.R
import ir.trader.journal.domain.model.TradeMistakeTag

internal fun mistakeTagResource(tag: String): Int = when (tag) {
    TradeMistakeTag.FOMO.name -> R.string.trade_mistake_fomo
    TradeMistakeTag.REVENGE.name -> R.string.trade_mistake_revenge
    TradeMistakeTag.EARLY_ENTRY.name -> R.string.trade_mistake_early_entry
    TradeMistakeTag.LATE_ENTRY.name -> R.string.trade_mistake_late_entry
    TradeMistakeTag.EARLY_EXIT.name -> R.string.trade_mistake_early_exit
    TradeMistakeTag.MOVED_STOP.name -> R.string.trade_mistake_moved_stop
    TradeMistakeTag.OVERRISK.name -> R.string.trade_mistake_overrisk
    TradeMistakeTag.IGNORED_SETUP.name -> R.string.trade_mistake_ignored_setup
    TradeMistakeTag.OVERTRADING.name -> R.string.trade_mistake_overtrading
    else -> R.string.trade_mistake_no_plan
}
