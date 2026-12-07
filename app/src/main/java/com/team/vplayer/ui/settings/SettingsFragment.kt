package com.team.vplayer.ui.settings

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import com.team.vplayer.R
import com.team.vplayer.common.ServiceLocator
import com.team.vplayer.common.network.OnlinePrefs
import com.team.vplayer.common.network.ServerConfig
import com.team.vplayer.data.prefs.Prefs
import com.team.vplayer.databinding.FragmentSettingsBinding

/** 设置页。**成员 A 拥有**。 */
class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    private lateinit var prefs: Prefs
    private lateinit var onlinePrefs: OnlinePrefs

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        prefs = Prefs(requireContext())
        onlinePrefs = OnlinePrefs(requireContext())

        binding.switchDark.isChecked = prefs.darkMode
        binding.switchAutoNext.isChecked = prefs.autoPlayNext
        binding.switchSubtitle.isChecked = prefs.subtitleEnabled

        binding.switchDark.setOnCheckedChangeListener { _, checked ->
            prefs.darkMode = checked
            AppCompatDelegate.setDefaultNightMode(
                if (checked) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO,
            )
        }
        binding.switchAutoNext.setOnCheckedChangeListener { _, checked -> prefs.autoPlayNext = checked }
        binding.switchSubtitle.setOnCheckedChangeListener { _, checked ->
            prefs.subtitleEnabled = checked
            // 立即生效（播放器在后台运行时也生效）
            ServiceLocator.playback.setSubtitlesEnabled(checked)
        }

        // 在线服务器地址（联网功能）
        binding.txtServerUrl.text = onlinePrefs.get().ifEmpty { "未设置" }
        binding.rowServerUrl.setOnClickListener { showServerUrlDialog() }

        binding.btnOverlayPermission.setOnClickListener {
            val ctx = requireContext()
            startActivity(
                Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:${ctx.packageName}"),
                ),
            )
        }

        binding.btnClearCache.setOnClickListener {
            requireContext().cacheDir.deleteRecursively()
            binding.txtAbout.text = "缓存已清理"
        }
    }

    private fun showServerUrlDialog() {
        val input = EditText(requireContext()).apply {
            hint = getString(R.string.settings_server_url_hint)
            setText(onlinePrefs.get())
            setSingleLine()
        }
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.settings_server_url)
            .setView(input)
            .setPositiveButton(R.string.confirm) { _, _ ->
                val url = input.text.toString().trim()
                if (url.isEmpty() || ServerConfig.normalize(url) != null) {
                    onlinePrefs.set(url)
                    binding.txtServerUrl.text = url.ifEmpty { "未设置" }
                    Toast.makeText(
                        requireContext(), R.string.settings_server_saved, Toast.LENGTH_SHORT,
                    ).show()
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}