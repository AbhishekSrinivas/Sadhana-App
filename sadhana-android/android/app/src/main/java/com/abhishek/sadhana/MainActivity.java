package com.abhishek.sadhana;

import android.os.Bundle;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        registerPlugin(SadhanaWidgetPlugin.class);
        super.onCreate(savedInstanceState);
    }
}
