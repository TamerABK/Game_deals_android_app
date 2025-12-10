package com.example.dealo.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.dealo.R
import com.example.dealo.ui.theme.DealoTheme

import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBar(
    modifier: Modifier = Modifier,
    onMenuClick: () -> Unit = {},
    onSearch: (String) -> Unit = {},
    onSearchClick: (String) -> Unit = {}
) {

    val appBarHeight = 100.dp

    TopAppBar(
        modifier = modifier
            .fillMaxWidth()
            .height(appBarHeight),
        navigationIcon = {

            IconButton(
                onClick = onMenuClick,
                modifier = Modifier.fillMaxHeight()
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.burger_menu),
                    contentDescription = "Open menu",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
        },
        title = {

            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth().padding(bottom = 22.dp, start = 16.dp),
                contentAlignment = Alignment.CenterStart
            ){
                SearchBar("", onValueChange = onSearch, onClick = onSearchClick)
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            scrolledContainerColor = Color.Transparent,
            navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
            titleContentColor = MaterialTheme.colorScheme.onBackground,
            actionIconContentColor = MaterialTheme.colorScheme.onBackground
        )
    )
}

@Preview(showBackground = true)
@Composable
fun TopBarPreview() {
    DealoTheme {
        TopBar()
    }
}
