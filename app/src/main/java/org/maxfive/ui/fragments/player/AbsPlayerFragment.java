package org.maxfive.ui.fragments.player;

import android.content.Context;
import android.content.Intent;
import android.view.MenuItem;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;

import org.maxfive.R;
import org.maxfive.dialogs.AddToPlaylistDialog;
import org.maxfive.dialogs.CreatePlaylistDialog;
import org.maxfive.dialogs.SleepTimerDialog;
import org.maxfive.dialogs.SongDetailDialog;
import org.maxfive.dialogs.SongShareDialog;
import org.maxfive.helper.MusicPlayerRemote;
import org.maxfive.interfaces.PaletteColorHolder;
import org.maxfive.model.Song;
import org.maxfive.ui.activities.tageditor.AbsTagEditorActivity;
import org.maxfive.ui.activities.tageditor.SongTagEditorActivity;
import org.maxfive.ui.fragments.AbsMusicServiceFragment;
import org.maxfive.util.MusicUtil;
import org.maxfive.util.NavigationUtil;

public abstract class AbsPlayerFragment extends AbsMusicServiceFragment implements Toolbar.OnMenuItemClickListener, PaletteColorHolder {

    private Callbacks callbacks;
    private static boolean isToolbarShown = true;

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        try {
            callbacks = (Callbacks) context;
        } catch (ClassCastException e) {
            throw new RuntimeException(context.getClass().getSimpleName() + " must implement " + Callbacks.class.getSimpleName());
        }
    }

    @Override
    public void onDetach() {
        super.onDetach();
        callbacks = null;
    }

    @Override
    public boolean onMenuItemClick(MenuItem item) {
        final Song song = MusicPlayerRemote.getCurrentSong();
        int _id = item.getItemId();
        if (_id == R.id.action_sleep_timer) {
            new SleepTimerDialog().show(getFragmentManager(), "SET_SLEEP_TIMER");
            return true;
        } else if (_id == R.id.action_toggle_favorite) {
            toggleFavorite(song);
            return true;
        } else if (_id == R.id.action_share) {
            SongShareDialog.create(song).show(getFragmentManager(), "SHARE_SONG");
            return true;
        } else if (_id == R.id.action_equalizer) {
            NavigationUtil.openEqualizer(getActivity());
            return true;
        } else if (_id == R.id.action_add_to_playlist) {
            AddToPlaylistDialog.create(song).show(getFragmentManager(), "ADD_PLAYLIST");
            return true;
        } else if (_id == R.id.action_clear_playing_queue) {
            MusicPlayerRemote.clearQueue();
            return true;
        } else if (_id == R.id.action_save_playing_queue) {
            CreatePlaylistDialog.create(MusicPlayerRemote.getPlayingQueue()).show(getActivity().getSupportFragmentManager(), "ADD_TO_PLAYLIST");
            return true;
        } else if (_id == R.id.action_tag_editor) {
            Intent intent = new Intent(getActivity(), SongTagEditorActivity.class);
            intent.putExtra(AbsTagEditorActivity.EXTRA_ID, song.id);
            startActivity(intent);
            return true;
        } else if (_id == R.id.action_details) {
            SongDetailDialog.create(song).show(getFragmentManager(), "SONG_DETAIL");
            return true;
        } else if (_id == R.id.action_go_to_album) {
            NavigationUtil.goToAlbum(getActivity(), song.albumId);
            return true;
        } else if (_id == R.id.action_go_to_artist) {
            NavigationUtil.goToArtist(getActivity(), song.artistId);
            return true;
        }
        return false;
    }

    protected void toggleFavorite(Song song) {
        MusicUtil.toggleFavorite(getActivity(), song);
    }

    protected boolean isToolbarShown() {
        return isToolbarShown;
    }

    protected void setToolbarShown(boolean toolbarShown) {
        isToolbarShown = toolbarShown;
    }

    protected void showToolbar(@Nullable final View toolbar) {
        if (toolbar == null) return;

        setToolbarShown(true);

        toolbar.setVisibility(View.VISIBLE);
        toolbar.animate().alpha(1f).setDuration(PlayerAlbumCoverFragment.VISIBILITY_ANIM_DURATION);
    }

    protected void hideToolbar(@Nullable final View toolbar) {
        if (toolbar == null) return;

        setToolbarShown(false);

        toolbar.animate().alpha(0f).setDuration(PlayerAlbumCoverFragment.VISIBILITY_ANIM_DURATION).withEndAction(() -> toolbar.setVisibility(View.GONE));
    }

    protected void toggleToolbar(@Nullable final View toolbar) {
        if (isToolbarShown()) {
            hideToolbar(toolbar);
        } else {
            showToolbar(toolbar);
        }
    }

    protected void checkToggleToolbar(@Nullable final View toolbar) {
        if (toolbar != null && !isToolbarShown() && toolbar.getVisibility() != View.GONE) {
            hideToolbar(toolbar);
        } else if (toolbar != null && isToolbarShown() && toolbar.getVisibility() != View.VISIBLE) {
            showToolbar(toolbar);
        }
    }

    protected String getUpNextAndQueueTime() {
        final long duration = MusicPlayerRemote.getQueueDurationMillis(MusicPlayerRemote.getPosition());

        return MusicUtil.buildInfoString(
            getResources().getString(R.string.up_next),
            MusicUtil.getReadableDurationString(duration)
        );
    }

    public abstract void onShow();

    public abstract void onHide();

    public abstract boolean onBackPressed();

    public Callbacks getCallbacks() {
        return callbacks;
    }

    public interface Callbacks {
        void onPaletteColorChanged();
    }
}
