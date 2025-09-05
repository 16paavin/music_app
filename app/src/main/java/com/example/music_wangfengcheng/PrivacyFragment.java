package com.example.music_wangfengcheng;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class PrivacyFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_privacy, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 设置内容文本中《用户协议》和《隐私政策》可点击
        TextView tvContent = view.findViewById(R.id.tv_content);
        String content = tvContent.getText().toString();
        SpannableString spannableString = new SpannableString(content);

        // 找到《用户协议》和《隐私政策》的位置
        int startUserAgreement = content.indexOf("《用户协议》");
        int endUserAgreement = startUserAgreement + "《用户协议》".length();
        int startPrivacyPolicy = content.indexOf("《隐私政策》");
        int endPrivacyPolicy = startPrivacyPolicy + "《隐私政策》".length();

        // 为《用户协议》设置点击事件
        ClickableSpan userAgreementSpan = new ClickableSpan() {
            @Override
            public void onClick(View widget) {
                openUrl("https://www.mi.com");
            }

            @Override
            public void updateDrawState(TextPaint ds) {
                super.updateDrawState(ds);
                ds.setUnderlineText(false); // 去掉下划线
                ds.setColor(getResources().getColor(android.R.color.holo_blue_dark)); // 设置颜色
            }
        };
        spannableString.setSpan(userAgreementSpan, startUserAgreement, endUserAgreement, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        // 为《隐私政策》设置点击事件
        ClickableSpan privacyPolicySpan = new ClickableSpan() {
            @Override
            public void onClick(View widget) {
                openUrl("https://www.xiaomiev.com/");
            }

            @Override
            public void updateDrawState(TextPaint ds) {
                super.updateDrawState(ds);
                ds.setUnderlineText(false); // 去掉下划线
                ds.setColor(getResources().getColor(android.R.color.holo_blue_dark)); // 设置颜色
            }
        };
        spannableString.setSpan(privacyPolicySpan, startPrivacyPolicy, endPrivacyPolicy, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        // 设置 TextView 可点击
        tvContent.setText(spannableString);
        tvContent.setMovementMethod(LinkMovementMethod.getInstance());

        view.findViewById(R.id.btn_disagree).setOnClickListener(v -> {
            requireActivity().finish();
        });

        view.findViewById(R.id.btn_agree).setOnClickListener(v -> {
            PreferenceManager preferenceManager = new PreferenceManager(requireContext());
            preferenceManager.setPrivacyAccepted(true);

            Intent intent = new Intent(requireContext(), MainActivity.class);
            try {
                startActivity(intent);
                requireActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                requireActivity().finish();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    private void openUrl(String url) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        try {
            startActivity(intent);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}