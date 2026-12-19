<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
xmlns:app="http://schemas.android.com/apk/res-auto"
android:id="@+id/about_root"
android:layout_width="match_parent"
android:layout_height="match_parent"
android:background="@color/paw_yellow"
android:orientation="vertical">

    <com.google.android.material.appbar.MaterialToolbar
android:id="@+id/toolbar_about"
android:layout_width="match_parent"
android:layout_height="?attr/actionBarSize"
android:background="@color/paw_yellow"
app:navigationIcon="?attr/homeAsUpIndicator"
app:navigationIconTint="@color/paw_brown_dark"
app:navigationContentDescription="Back to map"
app:title="About"
app:titleTextColor="@color/paw_brown_dark" />

    <ScrollView
android:layout_width="match_parent"
android:layout_height="0dp"
android:layout_weight="1"
android:background="@color/paw_cream">

        <LinearLayout
android:layout_width="match_parent"
android:layout_height="wrap_content"
android:gravity="center_horizontal"
android:orientation="vertical"
android:padding="24dp">

            <ImageView
android:layout_width="96dp"
android:layout_height="96dp"
android:contentDescription="PawsMap logo"
android:src="@mipmap/ic_launcher" />

            <TextView
android:layout_width="wrap_content"
android:layout_height="wrap_content"
android:layout_marginTop="8dp"
android:text="@string/app_name"
android:textColor="@color/paw_brown_dark"
android:textSize="28sp"
android:textStyle="bold" />

            <TextView
android:layout_width="wrap_content"
android:layout_height="wrap_content"
android:text="Version 1.0"
android:textColor="@color/paw_brown" />

            <TextView
android:layout_width="wrap_content"
android:layout_height="wrap_content"
android:layout_marginTop="12dp"
android:gravity="center"
android:text="A community map for stray cats and dogs. Report animals that need help, feeding spots and pets up for adoption, so rescuers, feeders and adopters can find them nearby."
android:textColor="@color/paw_brown_dark" />

            <com.google.android.material.card.MaterialCardView
android:layout_width="match_parent"
android:layout_height="wrap_content"
android:layout_marginTop="24dp"
app:cardBackgroundColor="@color/paw_yellow_light"
app:cardCornerRadius="16dp"
app:strokeWidth="0dp">

                <LinearLayout
android:layout_width="match_parent"
android:layout_height="wrap_content"
android:orientation="vertical"
android:padding="16dp">

                    <TextView
android:layout_width="wrap_content"
android:layout_height="wrap_content"
android:text="Developers"
android:textColor="@color/paw_brown_dark"
android:textSize="18sp"
android:textStyle="bold" />

                    <TextView
android:layout_width="wrap_content"
android:layout_height="wrap_content"
android:layout_marginTop="4dp"
android:text="Group: [GROUP]\nProgrammed code: [PROGRAM CODE]"
android:textColor="@color/paw_brown" />

                    <TextView
android:layout_width="wrap_content"
android:layout_height="wrap_content"
android:layout_marginTop="12dp"
android:lineSpacingExtra="4dp"
android:text="Muhamad Afiq Danial bin Abdul Waliyy\n2024776123\n\nWardina Safiah binti Faizal\n2024764917\n\nBatrishya binti Mudzaudin\n2024202604"
android:textColor="@color/paw_brown_dark" />
                </LinearLayout>
            </com.google.android.material.card.MaterialCardView>

            <TextView
android:layout_width="wrap_content"
android:layout_height="wrap_content"
android:layout_marginTop="24dp"
android:text="Website"
android:textColor="@color/paw_brown_dark"
android:textStyle="bold" />

            <TextView
android:layout_width="wrap_content"
android:layout_height="wrap_content"
android:autoLink="web"
android:gravity="center"
android:minHeight="48dp"
android:text="https://github.com/2024776123-web/pawsmap1"
android:textColorLink="@color/paw_brown" />

            <TextView
android:layout_width="wrap_content"
android:layout_height="wrap_content"
android:layout_marginTop="24dp"
android:gravity="center"
android:text="© 2026 PawsMap Team, UiTM Kelantan Branch, Machang Campus.\nAll rights reserved.\nMap data © Google."
android:textColor="@color/paw_brown"
android:textSize="12sp" />

        </LinearLayout>
    </ScrollView>
</LinearLayout>