package com.vehicle.information.trending.rtoexam.rto.Task_Fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListAdapter;
import android.widget.ListView;
import androidx.fragment.app.Fragment;
import com.vehicle.information.trending.rtoexam.rto.Task_Adapter.Task_CustomAdpter;
import com.vehicle.information.trending.rtoexam.rto.Task_Model.Task_SignModel;
import com.vehicle.information.trending.rtoexam.rto.R;
import java.util.ArrayList;

public class Task_SignFragment extends Fragment {
    Task_CustomAdpter ctm_adp;
    ListView secondListView;
    String str_language;
    private boolean isPageVisible = false;

    public Task_SignFragment(String str) {
        this.str_language = str;
    }

    @Override
    public String toString() {
        if ("gujarati".equalsIgnoreCase(this.str_language)) {
            return "ચિહ્નો";
        }
        if ("hindi".equalsIgnoreCase(this.str_language)) {
            return "प्रतीक";
        }
        if ("marathi".equalsIgnoreCase(this.str_language)) {
            return "चिन्हे";
        }
        if ("kannada".equalsIgnoreCase(this.str_language)) {
            return "ಚಿಹ್ನೆಗಳು";
        }
        if ("telugu".equalsIgnoreCase(this.str_language)) {
            return "చిహ్నాలు";
        }
        if ("tamil".equalsIgnoreCase(this.str_language)) {
            return "குறியீடுகள்";
        }
        return "Signs";
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View inflate = layoutInflater.inflate(R.layout.task_sign_fragment, viewGroup, false);
        this.secondListView = inflate.findViewById(R.id.secondListView);
        if ("gujarati".equalsIgnoreCase(this.str_language)) {
            this.ctm_adp = new Task_CustomAdpter(getActivity(), getSigns_gujarati(), this.str_language);
        } else if ("hindi".equalsIgnoreCase(this.str_language)) {
            this.ctm_adp = new Task_CustomAdpter(getActivity(), getSigns_hindi(), this.str_language);
        } else if ("marathi".equalsIgnoreCase(this.str_language)) {
            this.ctm_adp = new Task_CustomAdpter(getActivity(), getSigns_marathi(), this.str_language);
        } else if ("kannada".equalsIgnoreCase(this.str_language)) {
            this.ctm_adp = new Task_CustomAdpter(getActivity(), getSigns_kannada(), this.str_language);
        } else if ("telugu".equalsIgnoreCase(this.str_language)) {
            this.ctm_adp = new Task_CustomAdpter(getActivity(), getSigns_telugu(), this.str_language);
        } else if ("tamil".equalsIgnoreCase(this.str_language)) {
            this.ctm_adp = new Task_CustomAdpter(getActivity(), getSigns_tamil(), this.str_language);
        } else {
            this.ctm_adp = new Task_CustomAdpter(getActivity(), getSigns_english(), this.str_language);
        }
        this.secondListView.setAdapter((ListAdapter) this.ctm_adp);
        this.ctm_adp.setFragmentVisible(this.isPageVisible);
        return inflate;
    }

    public void setPageVisible(boolean isVisible) {
        this.isPageVisible = isVisible;
        if (this.ctm_adp != null) {
            this.ctm_adp.setFragmentVisible(isVisible);
        }
    }

    @Override
    public void setUserVisibleHint(boolean isVisibleToUser) {
        super.setUserVisibleHint(isVisibleToUser);
        setPageVisible(isVisibleToUser);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getContext() != null) {
            com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AnalyticsManager.getInstance(getContext())
                    .trackScreenViewManual("ExamSignsFragment", "Task_SignFragment");
        }
    }

    private ArrayList<Task_SignModel> getSigns_gujarati() {
        ArrayList<Task_SignModel> arrayList = new ArrayList<>();
        arrayList.add(new Task_SignModel("વાહન થોભો.", R.drawable.ic_symbol_1));
        arrayList.add(new Task_SignModel("ફરજીયાત ડાબી બાજુ રસ્તો રાખો.", R.drawable.ic_symbol_2));
        arrayList.add(new Task_SignModel("રસ્તો આપો.", R.drawable.ic_symbol_3));
        arrayList.add(new Task_SignModel("નો એન્ટ્રી", R.drawable.ic_symbol_4));
        arrayList.add(new Task_SignModel("જમણી બાજુ તીવ્ર વળાંક.", R.drawable.ic_symbol_5));
        arrayList.add(new Task_SignModel("રાહદારી માટે નું ક્રોસિંગ.", R.drawable.ic_symbol_6));
        arrayList.add(new Task_SignModel("જમણી બાજુ પાર્કિંગ માન્ય છે.", R.drawable.ic_symbol_7));
        arrayList.add(new Task_SignModel("U-Turn મનાઈ છે.", R.drawable.ic_symbol_8));
        arrayList.add(new Task_SignModel("હોર્ન વગાડવાની મનાઈ છે.", R.drawable.ic_symbol_9));
        arrayList.add(new Task_SignModel("આગળ સાંકડો બ્રીજ છે.", R.drawable.ic_symbol_10));
        arrayList.add(new Task_SignModel("ગતિ મર્યાદા નો અંત.", R.drawable.ic_symbol_11));
        arrayList.add(new Task_SignModel("આગળ સાંકડો રસ્તો છે.", R.drawable.ic_symbol_12));
        arrayList.add(new Task_SignModel("ઓવર ટેકિંગ ની મનાઈ છે.", R.drawable.ic_symbol_14));
        arrayList.add(new Task_SignModel("આગળ ક્રોસ રોડ છે (બે રસ્તાઓ ભેગા થાય છે / ચાર રસ્તા છે)", R.drawable.ic_symbol_15));
        arrayList.add(new Task_SignModel("ફરજીયાત આગળ વધો અથવા ડાબી બાજુ વાહન વાળી શકાય.", R.drawable.ic_symbol_16));
        arrayList.add(new Task_SignModel("હોર્ન વગાડવો ફરજીયાત છે.", R.drawable.ic_symbol_17));
        arrayList.add(new Task_SignModel("આગળ જમણી બાજુ રસ્તો છે.", R.drawable.ic_symbol_18));
        arrayList.add(new Task_SignModel("વાહન ને અલ્પ સમય માટે પણ ઉભું રાખવાની મનાઈ છે.", R.drawable.ic_symbol_19));
        arrayList.add(new Task_SignModel("સીધા જાઓ.", R.drawable.ic_symbol_20));
        arrayList.add(new Task_SignModel("બધા પ્રકાર ના વાહનો માટે પ્રવેશ બંધ.", R.drawable.ic_symbol_21));
        arrayList.add(new Task_SignModel("ટ્રક માટે પ્રવેશ ની મનાઈ છે.", R.drawable.ic_symbol_22));
        arrayList.add(new Task_SignModel("રાહદારી માટે મનાઈ છે.", R.drawable.ic_symbol_24));
        arrayList.add(new Task_SignModel("ડાબી બાજુ વાળવાની મનાઈ છે.", R.drawable.ic_symbol_25));
        arrayList.add(new Task_SignModel("૫૦ કિમી/કલાક કરતા વધુ ઝડપે વાહન ચલાવવું નહિ.", R.drawable.ic_symbol_26));
        arrayList.add(new Task_SignModel("ફરજીયાત સીધા જાઓ અથવા જમણી બાજુ વાળો.", R.drawable.ic_symbol_27));
        arrayList.add(new Task_SignModel("ડાબી બાજુ નો વળાંક.", R.drawable.caution_4));
        arrayList.add(new Task_SignModel("જમણી બાજુ ચીપિયા જેવો વળાંક.", R.drawable.ic_symbol_29));
        arrayList.add(new Task_SignModel("ડાબી બાજુ ચીપિયા જેવો વળાંક.", R.drawable.ic_symbol_30));
        arrayList.add(new Task_SignModel("વાંકો ચૂકો રસ્તો જમણી બાજુ.", R.drawable.ic_symbol_31));
        arrayList.add(new Task_SignModel("વાંકો ચૂકો રસ્તો ડાબી બાજુ.", R.drawable.ic_symbol_32));
        arrayList.add(new Task_SignModel("વાય ક્રોસિંગ", R.drawable.ic_symbol_33));
        arrayList.add(new Task_SignModel("એક્ષલ વજન ની મર્યાદા.", R.drawable.ic_symbol_34));
        arrayList.add(new Task_SignModel("ગોળ ફરીને જાઓ.", R.drawable.ic_symbol_35));
        arrayList.add(new Task_SignModel("ખાડા ટેકરા કે સ્પીડ બ્રેકર વાળો રસ્તો.", R.drawable.ic_symbol_51));
        arrayList.add(new Task_SignModel("જમણી બાજુ વાય ક્રોસિંગ.", R.drawable.ic_symbol_37));
        arrayList.add(new Task_SignModel("વાય ક્રોસિંગ ડાબી બાજુ.", R.drawable.ic_symbol_38));
        arrayList.add(new Task_SignModel("વાહન લપસી જાય એવો ચીકણો રસ્તો.", R.drawable.ic_symbol_39));
        arrayList.add(new Task_SignModel("છુટા પથ્થર વાળો રસ્તો.", R.drawable.ic_symbol_40));
        arrayList.add(new Task_SignModel("સાઇકલ માટે નું ક્રોસિંગ.", R.drawable.ic_symbol_41));
        arrayList.add(new Task_SignModel("રસ્તા ઉપર ઢોર-પશુ આવવાની શક્યતા છે.", R.drawable.ic_symbol_42));
        arrayList.add(new Task_SignModel("આગળ સ્કૂલ છે.", R.drawable.ic_symbol_43));
        arrayList.add(new Task_SignModel("રોડ ઉપર માણસ કામ કરે છે.", R.drawable.ic_symbol_44));
        arrayList.add(new Task_SignModel("ખડક ના પથ્થરો ઉપર થી પડે તેમ છે.", R.drawable.ic_symbol_45));
        arrayList.add(new Task_SignModel("નાસ્તા પાણી માટે નો સ્ટોલ છે.", R.drawable.ic_symbol_46));
        arrayList.add(new Task_SignModel("સીધુ ચઢાણ.", R.drawable.ic_symbol_47));
        arrayList.add(new Task_SignModel("સીધુ ઉતરાણ.", R.drawable.ic_symbol_48));
        arrayList.add(new Task_SignModel("આગળ રસ્તો પહોળો છે.", R.drawable.ic_symbol_49));
        arrayList.add(new Task_SignModel("ફાટક વાળું રેલ્વે ક્રોસિંગ", R.drawable.ic_symbol_13));
        arrayList.add(new Task_SignModel("ફાટક વગરનું રેલ્વે ક્રોસિંગ", R.drawable.ic_symbol_79));
        return arrayList;
    }

    private ArrayList<Task_SignModel> getSigns_hindi() {
        ArrayList<Task_SignModel> arrayList = new ArrayList<>();
        arrayList.add(new Task_SignModel("रुकिए", R.drawable.ic_symbol_1));
        arrayList.add(new Task_SignModel("बाएं मुड़ना अनिवार्य है", R.drawable.ic_symbol_2));
        arrayList.add(new Task_SignModel("रास्ता दीजिए", R.drawable.ic_symbol_3));
        arrayList.add(new Task_SignModel("प्रवेश निषेध", R.drawable.ic_symbol_4));
        arrayList.add(new Task_SignModel("दाएं तरफ तीव्र मोड़", R.drawable.ic_symbol_5));
        arrayList.add(new Task_SignModel("पैदल यात्री क्रॉसिंग", R.drawable.ic_symbol_6));
        arrayList.add(new Task_SignModel("दाहिनी ओर पार्किंग मान्य है", R.drawable.ic_symbol_7));
        arrayList.add(new Task_SignModel("यू-टर्न वर्जित", R.drawable.ic_symbol_8));
        arrayList.add(new Task_SignModel("हॉर्न बजाना मना है", R.drawable.ic_symbol_9));
        arrayList.add(new Task_SignModel("आगे संकरा पुल है", R.drawable.ic_symbol_10));
        arrayList.add(new Task_SignModel("गति सीमा समाप्त", R.drawable.ic_symbol_11));
        arrayList.add(new Task_SignModel("आगे संकरी सड़क है", R.drawable.ic_symbol_12));
        arrayList.add(new Task_SignModel("ओवरटेकिंग वर्जित", R.drawable.ic_symbol_14));
        arrayList.add(new Task_SignModel("चौराहा (क्रॉस रोड)", R.drawable.ic_symbol_15));
        arrayList.add(new Task_SignModel("अनिवार्य सीधे जाएं या बाएं मुड़ें", R.drawable.ic_symbol_16));
        arrayList.add(new Task_SignModel("हॉर्न बजाना अनिवार्य है", R.drawable.ic_symbol_17));
        arrayList.add(new Task_SignModel("दाएं मोड़ है", R.drawable.ic_symbol_18));
        arrayList.add(new Task_SignModel("गाड़ी खड़ी करना मना है", R.drawable.ic_symbol_19));
        arrayList.add(new Task_SignModel("सीधे जाएं", R.drawable.ic_symbol_20));
        arrayList.add(new Task_SignModel("सभी वाहनों का प्रवेश निषेध", R.drawable.ic_symbol_21));
        arrayList.add(new Task_SignModel("ट्रक का प्रवेश निषेध", R.drawable.ic_symbol_22));
        arrayList.add(new Task_SignModel("पैदल चलना मना है", R.drawable.ic_symbol_24));
        arrayList.add(new Task_SignModel("बाएं मुड़ना मना है", R.drawable.ic_symbol_25));
        arrayList.add(new Task_SignModel("50 किमी/घंटा से अधिक गति वर्जित", R.drawable.ic_symbol_26));
        arrayList.add(new Task_SignModel("अनिवार्य सीधे जाएं या दाएं मुड़ें", R.drawable.ic_symbol_27));
        arrayList.add(new Task_SignModel("बाएं मोड़", R.drawable.caution_4));
        arrayList.add(new Task_SignModel("दाएं हेयर पिन मोड़", R.drawable.ic_symbol_29));
        arrayList.add(new Task_SignModel("बाएं हेयर पिन मोड़", R.drawable.ic_symbol_30));
        arrayList.add(new Task_SignModel("दाएं घुमावदार सड़क", R.drawable.ic_symbol_31));
        arrayList.add(new Task_SignModel("बाएं घुमावदार सड़क", R.drawable.ic_symbol_32));
        arrayList.add(new Task_SignModel("वाई-इंटरसेक्शन", R.drawable.ic_symbol_33));
        arrayList.add(new Task_SignModel("धुरी भार सीमा", R.drawable.ic_symbol_34));
        arrayList.add(new Task_SignModel("गोल चक्कर", R.drawable.ic_symbol_35));
        arrayList.add(new Task_SignModel("उबड़-खाबड़ सड़क / गति ब्रेकर", R.drawable.ic_symbol_51));
        arrayList.add(new Task_SignModel("दाएं वाई-इंटरसेक्शन", R.drawable.ic_symbol_37));
        arrayList.add(new Task_SignModel("बाएं वाई-इंटरसेक्शन", R.drawable.ic_symbol_38));
        arrayList.add(new Task_SignModel("फिसलन भरी सड़क", R.drawable.ic_symbol_39));
        arrayList.add(new Task_SignModel("बिखरी बजरी / पत्थर", R.drawable.ic_symbol_40));
        arrayList.add(new Task_SignModel("साइकिल क्रॉसिंग", R.drawable.ic_symbol_41));
        arrayList.add(new Task_SignModel("पशु आने की संभावना", R.drawable.ic_symbol_42));
        arrayList.add(new Task_SignModel("आगे स्कूल है", R.drawable.ic_symbol_43));
        arrayList.add(new Task_SignModel("काम चालू है", R.drawable.ic_symbol_44));
        arrayList.add(new Task_SignModel("चट्टान गिरने की संभावना", R.drawable.ic_symbol_45));
        arrayList.add(new Task_SignModel("जलपान गृह", R.drawable.ic_symbol_46));
        arrayList.add(new Task_SignModel("सीधी चढ़ाई", R.drawable.ic_symbol_47));
        arrayList.add(new Task_SignModel("सीधी ढलान", R.drawable.ic_symbol_48));
        arrayList.add(new Task_SignModel("आगे सड़क चौड़ी है", R.drawable.ic_symbol_49));
        arrayList.add(new Task_SignModel("फाटक वाला रेलवे क्रॉसिंग", R.drawable.ic_symbol_13));
        arrayList.add(new Task_SignModel("मानवरहित (बिना फाटक) रेलवे क्रॉसिंग", R.drawable.ic_symbol_79));
        return arrayList;
    }

    private ArrayList<Task_SignModel> getSigns_marathi() {
        ArrayList<Task_SignModel> arrayList = new ArrayList<>();
        arrayList.add(new Task_SignModel("वाहन थांबवा (Stop)", R.drawable.ic_symbol_1));
        arrayList.add(new Task_SignModel("डाव्या बाजूने जाणे अनिवार्य आहे", R.drawable.ic_symbol_2));
        arrayList.add(new Task_SignModel("रस्ता द्या (Give Way)", R.drawable.ic_symbol_3));
        arrayList.add(new Task_SignModel("प्रवेश बंद (No Entry)", R.drawable.ic_symbol_4));
        arrayList.add(new Task_SignModel("उजवीकडे तीव्र वळण", R.drawable.ic_symbol_5));
        arrayList.add(new Task_SignModel("पादचारी क्रॉसिंग (झेब्रा क्रॉसिंग)", R.drawable.ic_symbol_6));
        arrayList.add(new Task_SignModel("उजव्या बाजूला पार्किंग उपलब्ध", R.drawable.ic_symbol_7));
        arrayList.add(new Task_SignModel("यू-टर्न घेण्यास मनाई आहे", R.drawable.ic_symbol_8));
        arrayList.add(new Task_SignModel("हॉर्न वाजवण्यास मनाई आहे", R.drawable.ic_symbol_9));
        arrayList.add(new Task_SignModel("पुढे अरुंद पूल आहे", R.drawable.ic_symbol_10));
        arrayList.add(new Task_SignModel("वेग मर्यादा समाप्त", R.drawable.ic_symbol_11));
        arrayList.add(new Task_SignModel("पुढे अरुंद रस्ता आहे", R.drawable.ic_symbol_12));
        arrayList.add(new Task_SignModel("ओव्हरटेक करण्यास मनाई आहे", R.drawable.ic_symbol_14));
        arrayList.add(new Task_SignModel("चौक (क्रॉस रोड पुढे आहे)", R.drawable.ic_symbol_15));
        arrayList.add(new Task_SignModel("अनिवार्यपणे पुढे जा किंवा डावीकडे वळा", R.drawable.ic_symbol_16));
        arrayList.add(new Task_SignModel("हॉर्न वाजवणे अनिवार्य आहे", R.drawable.ic_symbol_17));
        arrayList.add(new Task_SignModel("उजवीकडे बाजूचा रस्ता आहे", R.drawable.ic_symbol_18));
        arrayList.add(new Task_SignModel("वाहन थांबवण्यास किंवा उभे करण्यास सक्त मनाई", R.drawable.ic_symbol_19));
        arrayList.add(new Task_SignModel("सरळ पुढे जा", R.drawable.ic_symbol_20));
        arrayList.add(new Task_SignModel("सर्व वाहनांसाठी प्रवेश बंद", R.drawable.ic_symbol_21));
        arrayList.add(new Task_SignModel("ट्रकसाठी प्रवेश बंद", R.drawable.ic_symbol_22));
        arrayList.add(new Task_SignModel("पादचाऱ्यांना चालण्यास मनाई", R.drawable.ic_symbol_24));
        arrayList.add(new Task_SignModel("डावीकडे वळण्यास मनाई आहे", R.drawable.ic_symbol_25));
        arrayList.add(new Task_SignModel("५० किमी/तास पेक्षा जास्त वेगास मनाई", R.drawable.ic_symbol_26));
        arrayList.add(new Task_SignModel("अनिवार्यपणे पुढे जा किंवा उजवीकडे वळा", R.drawable.ic_symbol_27));
        arrayList.add(new Task_SignModel("डावीकडे वळण", R.drawable.caution_4));
        arrayList.add(new Task_SignModel("उजवे हेअरपिन वळण", R.drawable.ic_symbol_29));
        arrayList.add(new Task_SignModel("डावे हेअरपिन वळण", R.drawable.ic_symbol_30));
        arrayList.add(new Task_SignModel("उजवीकडे नागमोडी रस्ता", R.drawable.ic_symbol_31));
        arrayList.add(new Task_SignModel("डावीकडे नागमोडी रस्ता", R.drawable.ic_symbol_32));
        arrayList.add(new Task_SignModel("वाय-आकाराचा चौक", R.drawable.ic_symbol_33));
        arrayList.add(new Task_SignModel("ॲक्सल वजन मर्यादा", R.drawable.ic_symbol_34));
        arrayList.add(new Task_SignModel("गोल वाहतूक बेट (राउंडअबाउट)", R.drawable.ic_symbol_35));
        arrayList.add(new Task_SignModel("खडबडीत रस्ता / गतिरोधक", R.drawable.ic_symbol_51));
        arrayList.add(new Task_SignModel("उजवीकडे वाय-आकाराचा रस्ता", R.drawable.ic_symbol_37));
        arrayList.add(new Task_SignModel("डावीकडे वाय-आकाराचा रस्ता", R.drawable.ic_symbol_38));
        arrayList.add(new Task_SignModel("निसरडा रस्ता आहे", R.drawable.ic_symbol_39));
        arrayList.add(new Task_SignModel("रस्त्यावर सैल खडी / दगड", R.drawable.ic_symbol_40));
        arrayList.add(new Task_SignModel("सायकल क्रॉसिंग", R.drawable.ic_symbol_41));
        arrayList.add(new Task_SignModel("रस्त्यावर जनावरे येण्याची शक्यता", R.drawable.ic_symbol_42));
        arrayList.add(new Task_SignModel("पुढे शाळा आहे (हळू चालवा)", R.drawable.ic_symbol_43));
        arrayList.add(new Task_SignModel("रस्त्यावर काम सुरू आहे", R.drawable.ic_symbol_44));
        arrayList.add(new Task_SignModel("दरड / खडक कोसळण्याचा धोका", R.drawable.ic_symbol_45));
        arrayList.add(new Task_SignModel("उपहारगृह / चहा-नाश्ता केंद्र", R.drawable.ic_symbol_46));
        arrayList.add(new Task_SignModel("तीव्र चढण", R.drawable.ic_symbol_47));
        arrayList.add(new Task_SignModel("तीव्र उतार", R.drawable.ic_symbol_48));
        arrayList.add(new Task_SignModel("पुढे रस्ता रुंद होत आहे", R.drawable.ic_symbol_49));
        arrayList.add(new Task_SignModel("संरक्षित (फाटक असलेले) रेल्वे क्रॉसिंग", R.drawable.ic_symbol_13));
        arrayList.add(new Task_SignModel("मानवरहित रेल्वे क्रॉसिंग", R.drawable.ic_symbol_79));
        return arrayList;
    }

    private ArrayList<Task_SignModel> getSigns_kannada() {
        ArrayList<Task_SignModel> arrayList = new ArrayList<>();
        arrayList.add(new Task_SignModel("ವಾಹನ ನಿಲ್ಲಿಸಿ (Stop)", R.drawable.ic_symbol_1));
        arrayList.add(new Task_SignModel("ಎಡಭಾಗದಲ್ಲೇ ಕಡ್ಡಾಯವಾಗಿ ಚಲಿಸಿ", R.drawable.ic_symbol_2));
        arrayList.add(new Task_SignModel("ದಾರಿ ಬಿಡಿ (Give Way)", R.drawable.ic_symbol_3));
        arrayList.add(new Task_SignModel("ಪ್ರವೇಶ ನಿಷೇಧಿಸಲಾಗಿದೆ (No Entry)", R.drawable.ic_symbol_4));
        arrayList.add(new Task_SignModel("ಬಲಕ್ಕೆ ತೀಕ್ಷ್ಣ ತಿರುವು", R.drawable.ic_symbol_5));
        arrayList.add(new Task_SignModel("ಪಾದಚಾರಿ ಕ್ರಾಸಿಂಗ್ (ಝೀಬ್ರಾ ಕ್ರಾಸಿಂಗ್)", R.drawable.ic_symbol_6));
        arrayList.add(new Task_SignModel("ಬಲಭಾಗದಲ್ಲಿ ಪಾರ್ಕಿಂಗ್ ಅನುಮತಿಸಲಾಗಿದೆ", R.drawable.ic_symbol_7));
        arrayList.add(new Task_SignModel("ಯು-ಟರ್ನ್ ನಿಷೇಧಿಸಲಾಗಿದೆ", R.drawable.ic_symbol_8));
        arrayList.add(new Task_SignModel("ಹಾರ್ನ್ ಬಾರಿಸುವುದನ್ನು ನಿಷೇಧಿಸಲಾಗಿದೆ", R.drawable.ic_symbol_9));
        arrayList.add(new Task_SignModel("ಮುಂದೆ ಕಿರಿದಾದ ಸೇತುವೆ ಇದೆ", R.drawable.ic_symbol_10));
        arrayList.add(new Task_SignModel("ವೇಗದ ಮಿತಿ ಮುಕ್ತಾಯ", R.drawable.ic_symbol_11));
        arrayList.add(new Task_SignModel("ಮುಂದೆ ಕಿರಿದಾದ ರಸ್ತೆ ಇದೆ", R.drawable.ic_symbol_12));
        arrayList.add(new Task_SignModel("ಓವರ್‌ಟೇಕ್ ಮಾಡುವುದನ್ನು ನಿಷೇಧಿಸಲಾಗಿದೆ", R.drawable.ic_symbol_14));
        arrayList.add(new Task_SignModel("ನಾಲ್ಕು ರಸ್ತೆ ಕೂಡುವ ಜಾಗ (ಚೌಕ)", R.drawable.ic_symbol_15));
        arrayList.add(new Task_SignModel("ಕಡ್ಡಾಯವಾಗಿ ನೇರವಾಗಿ ಹೋಗಿ ಅಥವಾ ಎಡಕ್ಕೆ ತಿರುಗಿ", R.drawable.ic_symbol_16));
        arrayList.add(new Task_SignModel("ಕಡ್ಡಾಯವಾಗಿ ಹಾರ್ನ್ ಬಾರಿಸಿ", R.drawable.ic_symbol_17));
        arrayList.add(new Task_SignModel("ಬಲಕ್ಕೆ ರಸ್ತೆ ಇದೆ", R.drawable.ic_symbol_18));
        arrayList.add(new Task_SignModel("ವಾಹನ ನಿಲ್ಲಿಸುವುದನ್ನು ಕಟ್ಟುನಿಟ್ಟಾಗಿ ನಿಷೇಧಿಸಲಾಗಿದೆ", R.drawable.ic_symbol_19));
        arrayList.add(new Task_SignModel("ನೇರವಾಗಿ ಮುಂದೆ ಸಾಗಿ", R.drawable.ic_symbol_20));
        arrayList.add(new Task_SignModel("ಎಲ್ಲಾ ವಾಹನಗಳ ಪ್ರವೇಶ ನಿಷೇಧಿಸಲಾಗಿದೆ", R.drawable.ic_symbol_21));
        arrayList.add(new Task_SignModel("ಟ್ರಕ್‌ಗಳ ಪ್ರವೇಶ ನಿಷೇಧಿಸಲಾಗಿದೆ", R.drawable.ic_symbol_22));
        arrayList.add(new Task_SignModel("ಪಾದಚಾರಿಗಳಿಗೆ ಪ್ರವೇಶ ನಿಷೇಧಿಸಲಾಗಿದೆ", R.drawable.ic_symbol_24));
        arrayList.add(new Task_SignModel("ಎಡಕ್ಕೆ ತಿರುವು ನಿಷೇಧಿಸಲಾಗಿದೆ", R.drawable.ic_symbol_25));
        arrayList.add(new Task_SignModel("ಗಂಟೆಗೆ 50 ಕಿ.ಮೀ. ಗಿಂತ ವೇಗವಾಗಿ ಚಲಿಸಬಾರದು", R.drawable.ic_symbol_26));
        arrayList.add(new Task_SignModel("ಕಡ್ಡಾಯವಾಗಿ ನೇರವಾಗಿ ಹೋಗಿ ಅಥವಾ ಬಲಕ್ಕೆ ತಿರುಗಿ", R.drawable.ic_symbol_27));
        arrayList.add(new Task_SignModel("ಎಡಕ್ಕೆ ತಿರುವು", R.drawable.caution_4));
        arrayList.add(new Task_SignModel("ಬಲ ಹೇರ್‌ಪಿನ್ ತಿರುವು", R.drawable.ic_symbol_29));
        arrayList.add(new Task_SignModel("ಎಡ ಹೇರ್‌ಪಿನ್ ತಿರುವು", R.drawable.ic_symbol_30));
        arrayList.add(new Task_SignModel("ಬಲಕ್ಕೆ ಅಂಕುಡೊಂಕು ರಸ್ತೆ", R.drawable.ic_symbol_31));
        arrayList.add(new Task_SignModel("ಎಡಕ್ಕೆ ಅಂಕುಡೊಂಕು ರಸ್ತೆ", R.drawable.ic_symbol_32));
        arrayList.add(new Task_SignModel("ವೈ-ಆಕಾರದ ಜಂಕ್ಷನ್", R.drawable.ic_symbol_33));
        arrayList.add(new Task_SignModel("ಆಕ್ಸಲ್ ತೂಕದ ಮಿತಿ", R.drawable.ic_symbol_34));
        arrayList.add(new Task_SignModel("ವೃತ್ತಾಕಾರದ ಸಂಚಾರ (ರೌಂಡ್‌ಅಬೌಟ್)", R.drawable.ic_symbol_35));
        arrayList.add(new Task_SignModel("ಉಬ್ಬು / ಹಂಪ್ ಅಥವಾ ಕಚ್ಚಾ ರಸ್ತೆ", R.drawable.ic_symbol_51));
        arrayList.add(new Task_SignModel("ಬಲಕ್ಕೆ ವೈ-ಜಂಕ್ಷನ್", R.drawable.ic_symbol_37));
        arrayList.add(new Task_SignModel("ಎಡಕ್ಕೆ ವೈ-ಜಂಕ್ಷನ್", R.drawable.ic_symbol_38));
        arrayList.add(new Task_SignModel("ಜಾರು ರಸ್ತೆ", R.drawable.ic_symbol_39));
        arrayList.add(new Task_SignModel("ಸಡಿಲವಾದ ಜಲ್ಲಿಕಲ್ಲು ರಸ್ತೆ", R.drawable.ic_symbol_40));
        arrayList.add(new Task_SignModel("ಸೈಕಲ್ ಕ್ರಾಸಿಂಗ್", R.drawable.ic_symbol_41));
        arrayList.add(new Task_SignModel("ರಸ್ತೆಯಲ್ಲಿ ಜಾನುವಾರು ಬರುವ ಸಾಧ್ಯತೆ", R.drawable.ic_symbol_42));
        arrayList.add(new Task_SignModel("ಮುಂದೆ ಶಾಲೆ ಇದೆ (ನಿಧಾನವಾಗಿ ಚಲಿಸಿ)", R.drawable.ic_symbol_43));
        arrayList.add(new Task_SignModel("ರಸ್ತೆ ಕಾಮಗಾರಿ ಪ್ರಗತಿಯಲ್ಲಿದೆ", R.drawable.ic_symbol_44));
        arrayList.add(new Task_SignModel("ಬಂಡೆಗಳು ಉರುಳುವ ಅಪಾಯ", R.drawable.ic_symbol_45));
        arrayList.add(new Task_SignModel("ಉಪಹಾರ ಗೃಹ / ಚಹಾ ತಿಂಡಿ", R.drawable.ic_symbol_46));
        arrayList.add(new Task_SignModel("ಕಡಿದಾದ ಏರು ರಸ್ತೆ", R.drawable.ic_symbol_47));
        arrayList.add(new Task_SignModel("ಕಡಿದಾದ ಇಳಿಜಾರು ರಸ್ತೆ", R.drawable.ic_symbol_48));
        arrayList.add(new Task_SignModel("ಮುಂದೆ ಅಗಲವಾದ ರಸ್ತೆ ಇದೆ", R.drawable.ic_symbol_49));
        arrayList.add(new Task_SignModel("ಕಾವಲುಗಾರರಿರುವ ರೈಲ್ವೆ ಕ್ರಾಸಿಂಗ್", R.drawable.ic_symbol_13));
        arrayList.add(new Task_SignModel("ಕಾವಲುಗಾರನಿಲ್ಲದ ರೈಲ್ವೆ ಕ್ರಾಸಿಂಗ್", R.drawable.ic_symbol_79));
        return arrayList;
    }

    private ArrayList<Task_SignModel> getSigns_telugu() {
        ArrayList<Task_SignModel> arrayList = new ArrayList<>();
        arrayList.add(new Task_SignModel("వాహనాన్ని ఆపండి (Stop)", R.drawable.ic_symbol_1));
        arrayList.add(new Task_SignModel("ఎడమ వైపునే తప్పనిసరిగా వెళ్ళాలి", R.drawable.ic_symbol_2));
        arrayList.add(new Task_SignModel("దారి ఇవ్వండి (Give Way)", R.drawable.ic_symbol_3));
        arrayList.add(new Task_SignModel("ప్రవేశం నిషేధించబడింది (No Entry)", R.drawable.ic_symbol_4));
        arrayList.add(new Task_SignModel("కుడివైపు తీవ్రమైన మలుపు", R.drawable.ic_symbol_5));
        arrayList.add(new Task_SignModel("జీబ్రా క్రాసింగ్ (పాదచారుల దారి)", R.drawable.ic_symbol_6));
        arrayList.add(new Task_SignModel("కుడివైపు పార్కింగ్ అనుమతించబడింది", R.drawable.ic_symbol_7));
        arrayList.add(new Task_SignModel("యు-టర్న్ నిషేధం", R.drawable.ic_symbol_8));
        arrayList.add(new Task_SignModel("హారన్ మోగించడం నిషేధం", R.drawable.ic_symbol_9));
        arrayList.add(new Task_SignModel("ముందు ఇరుకైన వంతెన ఉంది", R.drawable.ic_symbol_10));
        arrayList.add(new Task_SignModel("వేగ పరిమితి ముగింపు", R.drawable.ic_symbol_11));
        arrayList.add(new Task_SignModel("ముందు ఇరుకైన రోడ్డు ఉంది", R.drawable.ic_symbol_12));
        arrayList.add(new Task_SignModel("ఓవర్‌టేక్ చేయడం నిషేధం", R.drawable.ic_symbol_14));
        arrayList.add(new Task_SignModel("నాలుగు రోడ్ల కూడలి (చౌరస్తా)", R.drawable.ic_symbol_15));
        arrayList.add(new Task_SignModel("తప్పనిసరిగా నేరుగా వెళ్ళండి లేదా ఎడమకు తిరగండి", R.drawable.ic_symbol_16));
        arrayList.add(new Task_SignModel("తప్పనిసరిగా హారన్ మోగించండి", R.drawable.ic_symbol_17));
        arrayList.add(new Task_SignModel("కుడివైపునకు రోడ్డు ఉంది", R.drawable.ic_symbol_18));
        arrayList.add(new Task_SignModel("వాహనం నిలపడం పూర్తిగా నిషేధం", R.drawable.ic_symbol_19));
        arrayList.add(new Task_SignModel("నేరుగా ముందుకు వెళ్ళండి", R.drawable.ic_symbol_20));
        arrayList.add(new Task_SignModel("అన్ని వాహనాల ప్రవేశం నిషేధం", R.drawable.ic_symbol_21));
        arrayList.add(new Task_SignModel("ట్రక్కుల ప్రవేశం నిషేధం", R.drawable.ic_symbol_22));
        arrayList.add(new Task_SignModel("పాదచారులకు ప్రవేశం నిషేధం", R.drawable.ic_symbol_24));
        arrayList.add(new Task_SignModel("ఎడమవైపు తిరగడం నిషేధం", R.drawable.ic_symbol_25));
        arrayList.add(new Task_SignModel("గంటకు 50 కి.మీ. మించి వేగం నిషేధం", R.drawable.ic_symbol_26));
        arrayList.add(new Task_SignModel("తప్పనిసరిగా నేరుగా వెళ్ళండి లేదా కుడివైపు తిరగండి", R.drawable.ic_symbol_27));
        arrayList.add(new Task_SignModel("ఎడమవైపు మలుపు", R.drawable.caution_4));
        arrayList.add(new Task_SignModel("కుడివైపు హెయిర్‌పిన్ మలుపు", R.drawable.ic_symbol_29));
        arrayList.add(new Task_SignModel("ఎడమవైపు హెయిర్‌పిన్ మలుపు", R.drawable.ic_symbol_30));
        arrayList.add(new Task_SignModel("కుడివైపు వంకరటింకర రోడ్డు", R.drawable.ic_symbol_31));
        arrayList.add(new Task_SignModel("ఎడమవైపు వంకరటింకర రోడ్డు", R.drawable.ic_symbol_32));
        arrayList.add(new Task_SignModel("వై-ఆకారపు కూడలి", R.drawable.ic_symbol_33));
        arrayList.add(new Task_SignModel("యాక్సిల్ బరువు పరిమితి", R.drawable.ic_symbol_34));
        arrayList.add(new Task_SignModel("రౌండ్‌అబౌట్ (వృత్తాకార కూడలి)", R.drawable.ic_symbol_35));
        arrayList.add(new Task_SignModel("హంపు / ఎగుడుదిగుడు రోడ్డు", R.drawable.ic_symbol_51));
        arrayList.add(new Task_SignModel("కుడివైపు వై-కూడలి", R.drawable.ic_symbol_37));
        arrayList.add(new Task_SignModel("ఎడమవైపు వై-కూడలి", R.drawable.ic_symbol_38));
        arrayList.add(new Task_SignModel("జారే రోడ్డు", R.drawable.ic_symbol_39));
        arrayList.add(new Task_SignModel("వదులుగా ఉన్న కంకర రోడ్డు", R.drawable.ic_symbol_40));
        arrayList.add(new Task_SignModel("సైకిల్ క్రాసింగ్", R.drawable.ic_symbol_41));
        arrayList.add(new Task_SignModel("జంతువులు వచ్చే అవకాశం ఉంది", R.drawable.ic_symbol_42));
        arrayList.add(new Task_SignModel("ముందు పాఠశాల ఉంది (నెమ్మదిగా వెళ్ళండి)", R.drawable.ic_symbol_43));
        arrayList.add(new Task_SignModel("రోడ్డు పనులు జరుగుతున్నాయి", R.drawable.ic_symbol_44));
        arrayList.add(new Task_SignModel("రాళ్ళు పడే ప్రమాదం ఉంది", R.drawable.ic_symbol_45));
        arrayList.add(new Task_SignModel("అల్పాహార కేంద్రం / హోటల్", R.drawable.ic_symbol_46));
        arrayList.add(new Task_SignModel("ఎత్తైన రోడ్డు (పైకి ఎక్కే దారి)", R.drawable.ic_symbol_47));
        arrayList.add(new Task_SignModel("దిగుడు రోడ్డు", R.drawable.ic_symbol_48));
        arrayList.add(new Task_SignModel("ముందు రోడ్డు వెడల్పుగా ఉంది", R.drawable.ic_symbol_49));
        arrayList.add(new Task_SignModel("కాపలా ఉన్న రైల్వే క్రాసింగ్", R.drawable.ic_symbol_13));
        arrayList.add(new Task_SignModel("కాపలా లేని రైల్వే క్రాసింగ్", R.drawable.ic_symbol_79));
        return arrayList;
    }

    private ArrayList<Task_SignModel> getSigns_tamil() {
        ArrayList<Task_SignModel> arrayList = new ArrayList<>();
        arrayList.add(new Task_SignModel("வாகனத்தை நிறுத்து (Stop)", R.drawable.ic_symbol_1));
        arrayList.add(new Task_SignModel("கட்டாயமாக இடதுபுறமே செல்ல வேண்டும்", R.drawable.ic_symbol_2));
        arrayList.add(new Task_SignModel("வழி விடுங்கள் (Give Way)", R.drawable.ic_symbol_3));
        arrayList.add(new Task_SignModel("நுழைவு தடை (No Entry)", R.drawable.ic_symbol_4));
        arrayList.add(new Task_SignModel("வலதுபுறம் கடுமையான வளைவு", R.drawable.ic_symbol_5));
        arrayList.add(new Task_SignModel("ஜீப்ரா கிராசிங் (பாதசாரிகள் பாதை)", R.drawable.ic_symbol_6));
        arrayList.add(new Task_SignModel("வலதுபுறம் பார்க்கிங் அனுமதிக்கப்பட்டுள்ளது", R.drawable.ic_symbol_7));
        arrayList.add(new Task_SignModel("யு-டர்ன் தடை செய்யப்பட்டுள்ளது", R.drawable.ic_symbol_8));
        arrayList.add(new Task_SignModel("ஹாரன் ஒலிப்பது தடை செய்யப்பட்டுள்ளது", R.drawable.ic_symbol_9));
        arrayList.add(new Task_SignModel("முன்னால் குறுகிய பாலம் உள்ளது", R.drawable.ic_symbol_10));
        arrayList.add(new Task_SignModel("வேக வரம்பு முடிவு", R.drawable.ic_symbol_11));
        arrayList.add(new Task_SignModel("முன்னால் குறுகிய சாலை உள்ளது", R.drawable.ic_symbol_12));
        arrayList.add(new Task_SignModel("முந்திச் செல்வது தடை செய்யப்பட்டுள்ளது", R.drawable.ic_symbol_14));
        arrayList.add(new Task_SignModel("நான்கு முனை சந்திப்பு (சதுக்கம்)", R.drawable.ic_symbol_15));
        arrayList.add(new Task_SignModel("கட்டாயமாக நேராகச் செல் அல்லது இடதுபுறம் திரும்பு", R.drawable.ic_symbol_16));
        arrayList.add(new Task_SignModel("கட்டாயமாக ஹாரன் ஒலிக்கவும்", R.drawable.ic_symbol_17));
        arrayList.add(new Task_SignModel("வலதுபுறம் கிளைப் பாதை உள்ளது", R.drawable.ic_symbol_18));
        arrayList.add(new Task_SignModel("வாகனத்தை நிறுத்த முற்றிலும் தடை", R.drawable.ic_symbol_19));
        arrayList.add(new Task_SignModel("நேராக செல்லவும்", R.drawable.ic_symbol_20));
        arrayList.add(new Task_SignModel("அனைத்து வாகனங்களுக்கும் நுழைவு தடை", R.drawable.ic_symbol_21));
        arrayList.add(new Task_SignModel("லாரிகளுக்கு நுழைவு தடை", R.drawable.ic_symbol_22));
        arrayList.add(new Task_SignModel("பாதசாரிகள் செல்ல தடை", R.drawable.ic_symbol_24));
        arrayList.add(new Task_SignModel("இடதுபுறம் திரும்ப தடை", R.drawable.ic_symbol_25));
        arrayList.add(new Task_SignModel("மணிக்கு 50 கி.மீ. வேக வரம்பு", R.drawable.ic_symbol_26));
        arrayList.add(new Task_SignModel("கட்டாயமாக நேராகச் செல் அல்லது வலதுபுறம் திரும்பு", R.drawable.ic_symbol_27));
        arrayList.add(new Task_SignModel("இடதுபுற வளைவு", R.drawable.caution_4));
        arrayList.add(new Task_SignModel("வலது கொண்டை ஊசி வளைவு", R.drawable.ic_symbol_29));
        arrayList.add(new Task_SignModel("இடது கொண்டை ஊசி வளைவு", R.drawable.ic_symbol_30));
        arrayList.add(new Task_SignModel("வலது வளைந்து நெளிந்த சாலை", R.drawable.ic_symbol_31));
        arrayList.add(new Task_SignModel("இடது வளைந்து நெளிந்த சாலை", R.drawable.ic_symbol_32));
        arrayList.add(new Task_SignModel("ஒய்-சந்திப்பு", R.drawable.ic_symbol_33));
        arrayList.add(new Task_SignModel("அச்சு எடை வரம்பு", R.drawable.ic_symbol_34));
        arrayList.add(new Task_SignModel("வட்டாரப் போக்குவரத்து (ரவுண்டானா)", R.drawable.ic_symbol_35));
        arrayList.add(new Task_SignModel("வேகத்தடை / கரடுமுரடான சாலை", R.drawable.ic_symbol_51));
        arrayList.add(new Task_SignModel("வலதுபுற ஒய்-சந்திப்பு", R.drawable.ic_symbol_37));
        arrayList.add(new Task_SignModel("இடதுபுற ஒய்-சந்திப்பு", R.drawable.ic_symbol_38));
        arrayList.add(new Task_SignModel("வழுக்கும் சாலை", R.drawable.ic_symbol_39));
        arrayList.add(new Task_SignModel("கற்கள் சிதறிய சாலை", R.drawable.ic_symbol_40));
        arrayList.add(new Task_SignModel("சைக்கிள் பாதை", R.drawable.ic_symbol_41));
        arrayList.add(new Task_SignModel("கால்நடைகள் கடக்கும் பகுதி", R.drawable.ic_symbol_42));
        arrayList.add(new Task_SignModel("முன்னால் பள்ளி உள்ளது (மெதுவாகச் செல்லவும்)", R.drawable.ic_symbol_43));
        arrayList.add(new Task_SignModel("சாலை வேலை நடக்கிறது", R.drawable.ic_symbol_44));
        arrayList.add(new Task_SignModel("பாறைகள் உருளும் அபாயம்", R.drawable.ic_symbol_45));
        arrayList.add(new Task_SignModel("சிற்றுண்டி சாலை / உணவகம்", R.drawable.ic_symbol_46));
        arrayList.add(new Task_SignModel("செங்குத்தான ஏற்றம்", R.drawable.ic_symbol_47));
        arrayList.add(new Task_SignModel("செங்குத்தான இறக்கம்", R.drawable.ic_symbol_48));
        arrayList.add(new Task_SignModel("முன்னால் சாலை அகலமாகிறது", R.drawable.ic_symbol_49));
        arrayList.add(new Task_SignModel("காவலர் உள்ள ரயில்வே லெவல் கிராசிங்", R.drawable.ic_symbol_13));
        arrayList.add(new Task_SignModel("ஆளில்லா ரயில்வே லெவல் கிராசிங்", R.drawable.ic_symbol_79));
        return arrayList;
    }

    private ArrayList<Task_SignModel> getSigns_english() {
        ArrayList<Task_SignModel> arrayList = new ArrayList<>();
        arrayList.add(new Task_SignModel("Stop", R.drawable.ic_symbol_1));
        arrayList.add(new Task_SignModel("Compulsory Keep Left", R.drawable.ic_symbol_2));
        arrayList.add(new Task_SignModel("Give Way", R.drawable.ic_symbol_3));
        arrayList.add(new Task_SignModel("No Entry", R.drawable.ic_symbol_4));
        arrayList.add(new Task_SignModel("Right Hand Curve", R.drawable.ic_symbol_5));
        arrayList.add(new Task_SignModel("Pedestrian Crossing", R.drawable.ic_symbol_6));
        arrayList.add(new Task_SignModel("Parking This Side", R.drawable.ic_symbol_7));
        arrayList.add(new Task_SignModel("U-Turn Prohibited", R.drawable.ic_symbol_8));
        arrayList.add(new Task_SignModel("Horn Prohibited", R.drawable.ic_symbol_9));
        arrayList.add(new Task_SignModel("Narrow Bridge Ahead", R.drawable.ic_symbol_10));
        arrayList.add(new Task_SignModel("Speed Limit Ends", R.drawable.ic_symbol_11));
        arrayList.add(new Task_SignModel("Narrow Road Ahead", R.drawable.ic_symbol_12));
        arrayList.add(new Task_SignModel("Overtaking Prohibited", R.drawable.ic_symbol_14));
        arrayList.add(new Task_SignModel("Cross Road Ahead", R.drawable.ic_symbol_15));
        arrayList.add(new Task_SignModel("Compulsory Ahead or Turn Left", R.drawable.ic_symbol_16));
        arrayList.add(new Task_SignModel("Compulsory Sound Horn", R.drawable.ic_symbol_17));
        arrayList.add(new Task_SignModel("Side Road Right", R.drawable.ic_symbol_18));
        arrayList.add(new Task_SignModel("No Stopping or Standing", R.drawable.ic_symbol_19));
        arrayList.add(new Task_SignModel("Compulsory Ahead (Go Straight)", R.drawable.ic_symbol_20));
        arrayList.add(new Task_SignModel("All Motor Vehicles Prohibited", R.drawable.ic_symbol_21));
        arrayList.add(new Task_SignModel("Trucks Prohibited", R.drawable.ic_symbol_22));
        arrayList.add(new Task_SignModel("Pedestrians Prohibited", R.drawable.ic_symbol_24));
        arrayList.add(new Task_SignModel("Left Turn Prohibited", R.drawable.ic_symbol_25));
        arrayList.add(new Task_SignModel("Speed Limit 50 km/h", R.drawable.ic_symbol_26));
        arrayList.add(new Task_SignModel("Compulsory Ahead or Turn Right", R.drawable.ic_symbol_27));
        arrayList.add(new Task_SignModel("Left Hand Curve", R.drawable.caution_4));
        arrayList.add(new Task_SignModel("Right Hairpin Bend", R.drawable.ic_symbol_29));
        arrayList.add(new Task_SignModel("Left Hairpin Bend", R.drawable.ic_symbol_30));
        arrayList.add(new Task_SignModel("Right Reverse Bend", R.drawable.ic_symbol_31));
        arrayList.add(new Task_SignModel("Left Reverse Bend", R.drawable.ic_symbol_32));
        arrayList.add(new Task_SignModel("Y-Intersection", R.drawable.ic_symbol_33));
        arrayList.add(new Task_SignModel("Axle Weight Limit", R.drawable.ic_symbol_34));
        arrayList.add(new Task_SignModel("Roundabout", R.drawable.ic_symbol_35));
        arrayList.add(new Task_SignModel("Hump or Rough Road", R.drawable.ic_symbol_51));
        arrayList.add(new Task_SignModel("Right Y-Intersection", R.drawable.ic_symbol_37));
        arrayList.add(new Task_SignModel("Left Y-Intersection", R.drawable.ic_symbol_38));
        arrayList.add(new Task_SignModel("Slippery Road", R.drawable.ic_symbol_39));
        arrayList.add(new Task_SignModel("Loose Gravel", R.drawable.ic_symbol_40));
        arrayList.add(new Task_SignModel("Cycle Crossing", R.drawable.ic_symbol_41));
        arrayList.add(new Task_SignModel("Cattle Crossing", R.drawable.ic_symbol_42));
        arrayList.add(new Task_SignModel("School Ahead", R.drawable.ic_symbol_43));
        arrayList.add(new Task_SignModel("Men at Work", R.drawable.ic_symbol_44));
        arrayList.add(new Task_SignModel("Falling Rocks", R.drawable.ic_symbol_45));
        arrayList.add(new Task_SignModel("Light Refreshment", R.drawable.ic_symbol_46));
        arrayList.add(new Task_SignModel("Steep Ascent", R.drawable.ic_symbol_47));
        arrayList.add(new Task_SignModel("Steep Descent", R.drawable.ic_symbol_48));
        arrayList.add(new Task_SignModel("Road Widens Ahead", R.drawable.ic_symbol_49));
        arrayList.add(new Task_SignModel("Guarded Railway Crossing", R.drawable.ic_symbol_13));
        arrayList.add(new Task_SignModel("Unguarded Railway Crossing", R.drawable.ic_symbol_79));
        return arrayList;
    }
}