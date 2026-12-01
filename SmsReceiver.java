package ir.nivoplus.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.provider.Telephony;

/* Receives SMS broadcasts only after the user grants RECEIVE_SMS.
   This starter stores nothing automatically: the user reviews messages in the inbox screen. */
public class SmsReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        // The inbox screen reads recent SMS after explicit READ_SMS permission.
        // No bank message is silently converted into a financial transaction.
    }
}
