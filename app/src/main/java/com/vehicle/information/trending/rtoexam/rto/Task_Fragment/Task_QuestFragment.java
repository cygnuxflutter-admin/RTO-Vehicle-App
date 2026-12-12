package com.vehicle.information.trending.rtoexam.rto.Task_Fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListAdapter;
import android.widget.ListView;
import androidx.fragment.app.Fragment;
import com.vehicle.information.trending.rtoexam.rto.Task_DataBase.Task_DBHandler;
import com.vehicle.information.trending.rtoexam.rto.Task_DataBase.Task_HardQuestionsBank;
import com.vehicle.information.trending.rtoexam.rto.Task_Extra.Task_QueConstructor;
import com.vehicle.information.trending.rtoexam.rto.Task_Adapter.Task_QuestionListAdapter;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AdaptiveDifficultyHelper;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AnalyticsManager;
import com.vehicle.information.trending.rtoexam.rto.R;
import java.util.ArrayList;

public class Task_QuestFragment extends Fragment {
    ListView ivQuestions;
    ArrayList questionList;
    String str_language;
    Task_QuestionListAdapter questAdapter;
    private boolean isPageVisible = true;

    public Task_QuestFragment(String str) {
        this.str_language = str;
    }

    @Override
    public String toString() {
        if ("gujarati".equalsIgnoreCase(this.str_language)) {
            return "પ્રશ્નો";
        }
        if ("hindi".equalsIgnoreCase(this.str_language) || "marathi".equalsIgnoreCase(this.str_language)) {
            return "प्रश्न";
        }
        if ("kannada".equalsIgnoreCase(this.str_language)) {
            return "ಪ್ರಶ್ನೆಗಳು";
        }
        if ("telugu".equalsIgnoreCase(this.str_language)) {
            return "ప్రశ్నలు";
        }
        if ("tamil".equalsIgnoreCase(this.str_language)) {
            return "கேள்விகள்";
        }
        return "Questions";
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View inflate = layoutInflater.inflate(R.layout.task_question_fragment, viewGroup, false);
        this.ivQuestions = inflate.findViewById(R.id.firstListView);
        Task_DBHandler dbHandler = new Task_DBHandler(getContext());
        Task_HardQuestionsBank.ensureHardQuestionsLoaded(dbHandler, this.str_language);
        ArrayList rawList = dbHandler.getAllQuestions();
        this.questionList = prioritizeHardQuestionsFirst(rawList);
        this.questAdapter = new Task_QuestionListAdapter(getActivity(), this.questionList, this.str_language);
        this.ivQuestions.setAdapter((ListAdapter) this.questAdapter);
        this.questAdapter.setFragmentVisible(this.isPageVisible);
        return inflate;
    }

    private ArrayList prioritizeHardQuestionsFirst(ArrayList rawList) {
        ArrayList hardFirst = new ArrayList();
        if (rawList == null || rawList.isEmpty()) {
            return hardFirst;
        }
        ArrayList standard = new ArrayList();
        for (Object obj : rawList) {
            if (obj instanceof Task_QueConstructor) {
                Task_QueConstructor q = (Task_QueConstructor) obj;
                if (Task_AdaptiveDifficultyHelper.isHardQuestion(q)) {
                    hardFirst.add(q);
                } else {
                    standard.add(q);
                }
            }
        }
        hardFirst.addAll(standard);
        return hardFirst;
    }

    public void setPageVisible(boolean isVisible) {
        this.isPageVisible = isVisible;
        if (this.questAdapter != null) {
            this.questAdapter.setFragmentVisible(isVisible);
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
            Task_AnalyticsManager.getInstance(getContext()).trackScreenViewManual("ExamQuestionsFragment", "Task_QuestFragment");
        }
    }
}
